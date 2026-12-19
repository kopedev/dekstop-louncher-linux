package id.kope.desktop.launcher

/** Pencarian aplikasi: awalan nama dulu, lalu yang mengandung kata. Tanpa dependensi Android agar bisa diuji. */
object AppSearch {
    fun <T> filter(items: List<T>, query: String, label: (T) -> String): List<T> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return items
        val starts = ArrayList<T>()
        val contains = ArrayList<T>()
        for (item in items) {
            val l = label(item).lowercase()
            when {
                l.startsWith(q) -> starts.add(item)
                l.contains(q) -> contains.add(item)
            }
        }
        return starts + contains
    }
}
