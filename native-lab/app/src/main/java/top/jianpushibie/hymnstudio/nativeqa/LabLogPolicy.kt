package top.jianpushibie.hymnstudio.nativeqa

/** Pure offline log rotation policy. No production source or dependencies. */
internal object LabLogPolicy {
    const val MAX_BYTES = 256 * 1024L
    fun acceptsEntry(bytes: Long): Boolean = bytes in 1..MAX_BYTES
    fun shouldRotate(current: Long, entry: Long): Boolean =
        current >= 0 && acceptsEntry(entry) && current > MAX_BYTES - entry
}
