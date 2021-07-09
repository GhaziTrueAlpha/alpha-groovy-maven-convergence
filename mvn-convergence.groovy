#!/usr/bin/env groovy
// mvn-convergence.groovy - inspect mvn dependency:tree text output for version conflicts.

class Entry {
    String group
    String artifact
    String version
    String scope
    int depth
    int order
    String key() { group + ':' + artifact }
}

void usage(PrintStream out) {
    out.println 'mvn-convergence - inspect mvn dependency:tree text output for version conflicts'
    out.println 'usage: groovy mvn-convergence.groovy <tree-file>'
}

List<String> parseCoords(String raw) {
    def parts = raw.trim().split(':') as List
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
    return [group, artifact, version, scope]
}

List<Entry> parseTree(File file) {
    def prefixChars = ['|', '+', '-', String.valueOf((char) 92), ' '] as Set
    def entries = []
    int order = 0
    file.eachLine { rawLine ->
        String line = rawLine.trim()
        if (!line || !line.contains(':')) return
        int prefixLen = 0
        while (prefixLen < line.length() && prefixChars.contains(line.substring(prefixLen, prefixLen + 1))) {
            prefixLen++
        }
        String rest = line.substring(prefixLen)
        if (!rest) return
        int depth = prefixLen.intdiv(3)
        def coords = parseCoords(rest)
        if (coords == null) return
        entries << new Entry(group: coords[0], artifact: coords[1], version: coords[2], scope: coords[3], depth: depth, order: order++)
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
            def seen = sorted.collect { Entry e -> [version: e.version, depth: e.depth, scope: e.scope] }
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
            sb << '\n'
        }
    }
    return sb.toString()
}

int run(String[] argv) {
    if (argv.length != 1 || argv[0] == '-h' || argv[0] == '--help') {
        usage(argv.length == 1 ? System.out : System.err)
        return argv.length == 1 ? 0 : 2
    }
    File file = new File(argv[0])
    if (!file.isFile()) {
        System.err.println 'tree file not found: ' + argv[0]
        return 2
    }
    def entries = parseTree(file)
    def report = buildReport(entries)
    print renderText(report, argv[0])
    return 0
}

System.exit(run(args))
