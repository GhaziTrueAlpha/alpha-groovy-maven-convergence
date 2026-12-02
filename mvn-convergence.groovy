#!/usr/bin/env groovy
// mvn-convergence.groovy - inspect mvn dependency:tree text output for version conflicts.

class Entry {
    String group
    String artifact
    String version
    String scope
    int depth
    int order
    List<String> via = []
    String key() { group + ':' + artifact }
}

void usage(PrintStream out) {
    out.println 'mvn-convergence - pin conflicting versions from mvn dependency:tree text output'
    out.println 'usage: groovy mvn-convergence.groovy [--emit-pom | --json] [--strict] <tree-file>'
    out.println '  --emit-pom  print a dependencyManagement XML snippet pinning nearest-wins versions'
    out.println '  --json      print the report as JSON'
    out.println '  --strict    exit 1 when version conflicts are found'
    out.println 'exit codes: 0 ok, 1 conflicts with --strict, 2 usage or input error'
}

String cleanCoords(String raw) {
    int idx = raw.indexOf(' (')
    String s = idx >= 0 ? raw.substring(0, idx) : raw
    return s.trim()
}

List<String> parseCoords(String raw) {
    def cleaned = cleanCoords(raw)
    def parts = cleaned.split(':') as List
    if (parts.size() < 4) return null
    String group = parts[0].trim()
    String artifact = parts[1].trim()
    String version
    String scope = ''
    if (parts.size() >= 6) {
        version = parts[4].trim()
        scope = parts[5].trim()
    } else if (parts.size() == 5) {
        version = parts[3].trim()
        scope = parts[4].trim()
    } else {
        version = parts[3].trim()
    }
    if (!group || !artifact || !version) return null
    if (group.contains(' ') || artifact.contains(' ') || version.contains(' ')) return null
    return [group, artifact, version, scope]
}

List<Entry> parseTree(File file) {
    def prefixChars = ['|', '+', '-', String.valueOf((char) 92), ' '] as Set
    def entries = []
    def ancestors = [:]
    int order = 0
    file.eachLine { rawLine ->
        String line = rawLine.trim()
        if (line.startsWith('[INFO]')) line = line.substring(6).trim()
        if (!line || line.startsWith('---') || line.startsWith('BUILD ') || line.startsWith('[')) return
        if (!line.contains(':')) return
        int prefixLen = 0
        while (prefixLen < line.length() && prefixChars.contains(line.substring(prefixLen, prefixLen + 1))) {
            prefixLen++
        }
        String rest = line.substring(prefixLen)
        if (!rest) return
        int depth = prefixLen.intdiv(3)
        def coords = parseCoords(rest)
        if (coords == null) return
        int safeDepth = depth
        while (safeDepth > 0 && !ancestors.containsKey(safeDepth - 1)) {
            safeDepth--
        }
        List<String> via = []
        if (safeDepth > 0) {
            via = new ArrayList<String>(ancestors[safeDepth - 1])
        }
        def e = new Entry(group: coords[0], artifact: coords[1], version: coords[2], scope: coords[3], depth: safeDepth, order: order++, via: via)
        entries << e
        ancestors[safeDepth] = new ArrayList<String>(via + [e.key() + ':' + e.version])
        def deeper = ancestors.keySet().findAll { it > safeDepth }
        deeper.each { ancestors.remove(it) }
    }
    return entries
}

Map buildReport(List<Entry> entries) {
    def byKey = new LinkedHashMap<String, List<Entry>>()
    entries.each { Entry e ->
        if (e.depth == 0) return
        def list = byKey[e.key()]
        if (list == null) {
            list = []
            byKey[e.key()] = list
        }
        list << e
    }
    def conflicts = []
    byKey.each { String key, List<Entry> list ->
        def versions = list.collect { it.version }.unique()
        if (versions.size() > 1) {
            def sorted = list.sort(false) { a, b -> (a.depth <=> b.depth) ?: (a.order <=> b.order) }
            Entry winner = sorted.first()
            def seen = sorted.collect { Entry e -> [version: e.version, depth: e.depth, scope: e.scope, via: e.via] }
            conflicts << [key: key, group: winner.group, artifact: winner.artifact, winner: winner.version, winnerDepth: winner.depth, versions: versions, seen: seen]
        }
    }
    conflicts.sort { a, b -> (a.group <=> b.group) ?: (a.artifact <=> b.artifact) }
    return [entries: entries, byKey: byKey, conflicts: conflicts]
}

String renderText(Map report, String source) {
    def sb = new StringBuilder()
    int depCount = report.entries.count { it.depth > 0 }
    sb << 'tree: ' << source << '\n'
    sb << 'dependencies: ' << depCount << '  artifacts: ' << report.byKey.size() << '  conflicts: ' << report.conflicts.size() << '\n'
    if (report.conflicts.isEmpty()) {
        sb << 'no version conflicts detected\n'
        return sb.toString()
    }
    report.conflicts.each { c ->
        sb << '\n' << c.key << ' -> pin ' << c.winner << '\n'
        c.seen.eachWithIndex { row, int idx ->
            sb << (idx == 0 ? '  winner ' : '  other  ')
            sb << row.version << ' depth=' << row.depth
            if (row.scope) sb << ' scope=' << row.scope
            if (row.via != null && !row.via.isEmpty()) sb << ' via=' << row.via.join(' > ')
            sb << '\n'
        }
    }
    return sb.toString()
}

String escapeXml(String s) {
    return s.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
}

String renderPomSnippet(Map report) {
    def sb = new StringBuilder()
    sb << '  <dependencyManagement>\n    <dependencies>\n'
    report.conflicts.each { c ->
        sb << '      <dependency>\n'
        sb << '        <groupId>' << escapeXml((String) c.group) << '</groupId>\n'
        sb << '        <artifactId>' << escapeXml((String) c.artifact) << '</artifactId>\n'
        sb << '        <version>' << escapeXml((String) c.winner) << '</version>\n'
        sb << '      </dependency>\n'
    }
    sb << '    </dependencies>\n  </dependencyManagement>\n'
    return sb.toString()
}

String jsonEscape(String s) {
    def sb = new StringBuilder()
    for (int i = 0; i < s.length(); i++) {
        char c = s.charAt(i)
        int code = (int) c
        if (code == 34) sb << ((char) 92) << '"'
        else if (code == 92) sb << ((char) 92) << ((char) 92)
        else if (code == 10) sb << ((char) 92) << 'n'
        else if (code == 13) sb << ((char) 92) << 'r'
        else if (code == 9) sb << ((char) 92) << 't'
        else if (code < 32) sb << ((char) 92) << 'u' << String.format('%04x', code)
        else sb << c
    }
    return sb.toString()
}

String q(String s) {
    return '"' + jsonEscape(s) + '"'
}

String renderJson(Map report, String source) {
    def sb = new StringBuilder()
    sb << '{'
    sb << q('source') << ':' << q(source) << ','
    sb << q('dependencies') << ':' << report.entries.count { it.depth > 0 } << ','
    sb << q('artifacts') << ':' << report.byKey.size() << ','
    sb << q('conflicts') << ':['
    report.conflicts.eachWithIndex { c, int idx ->
        if (idx > 0) sb << ','
        sb << '{'
        sb << q('group') << ':' << q((String) c.group) << ','
        sb << q('artifact') << ':' << q((String) c.artifact) << ','
        sb << q('winner') << ':' << q((String) c.winner) << ','
        sb << q('seen') << ':['
        c.seen.eachWithIndex { row, int ridx ->
            if (ridx > 0) sb << ','
            sb << '{'
            sb << q('version') << ':' << q((String) row.version) << ','
            sb << q('depth') << ':' << row.depth << ','
            sb << q('scope') << ':' << q((String) row.scope) << ','
            sb << q('via') << ':['
            row.via.eachWithIndex { v, int vidx ->
                if (vidx > 0) sb << ','
                sb << q((String) v)
            }
            sb << ']'
            sb << '}'
        }
        sb << ']'
        sb << '}'
    }
    sb << ']'
    sb << '}'
    return sb.toString()
}

int run(String[] argv) {
    boolean emitPom = false
    boolean json = false
    boolean strict = false
    def files = []
    for (int i = 0; i < argv.length; i++) {
        String a = argv[i]
        if (a == '--emit-pom') emitPom = true
        else if (a == '--json') json = true
        else if (a == '--strict') strict = true
        else if (a == '-h' || a == '--help') { usage(System.out); return 0 }
        else if (a.startsWith('--')) {
            System.err.println 'unknown option: ' + a
            return 2
        } else {
            files << a
        }
    }
    if (files.size() != 1) {
        usage(System.err)
        return 2
    }
    if (emitPom && json) {
        System.err.println '--emit-pom and --json cannot be combined'
        return 2
    }
    File file = new File(files[0])
    if (!file.isFile()) {
        System.err.println 'tree file not found: ' + files[0]
        return 2
    }
    def entries = parseTree(file)
    int dependencyCount = entries.count { it.depth > 0 }
    if (dependencyCount == 0) {
        System.err.println 'no dependency coordinates found in ' + files[0]
        return 2
    }
    def report = buildReport(entries)
    if (emitPom) {
        print renderPomSnippet(report)
    } else if (json) {
        println renderJson(report, files[0])
    } else {
        print renderText(report, files[0])
    }
    if (strict && !report.conflicts.isEmpty()) return 1
    return 0
}

System.exit(run(args))
