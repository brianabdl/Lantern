package com.lantern.android

/**
 * Apps whose label contains [query], best match first, since Enter launches the first one:
 * label starts with the query, then a word in it does, then it appears anywhere. Ties go to
 * the most launched app, then keep the order of [apps] (alphabetical).
 */
fun rankMatches(apps: List<AppEntry>, query: String, launches: Map<String, Int>): List<AppEntry> {
    if (query.isEmpty()) return apps
    val q = query.lowercase()
    return apps
        .mapNotNull { app -> matchTier(app.label.lowercase(), q)?.let { app to it } }
        .sortedWith(compareBy({ it.second }, { -(launches[it.first.key] ?: 0) }))
        .map { it.first }
}

/** 0 = label prefix, 1 = word prefix, 2 = anywhere, null = no match. */
private fun matchTier(label: String, q: String): Int? {
    var i = label.indexOf(q)
    if (i < 0) return null
    if (i == 0) return 0
    while (i > 0) {
        if (!label[i - 1].isLetterOrDigit()) return 1
        i = label.indexOf(q, i + 1)
    }
    return 2
}
