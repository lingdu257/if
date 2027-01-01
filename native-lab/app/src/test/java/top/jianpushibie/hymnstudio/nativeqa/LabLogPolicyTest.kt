package top.jianpushibie.hymnstudio.nativeqa

import org.junit.Assert.*
import org.junit.Test

class LabLogPolicyTest {
    @Test fun boundedEntries() {
        assertFalse(LabLogPolicy.acceptsEntry(0))
        assertTrue(LabLogPolicy.acceptsEntry(LabLogPolicy.MAX_BYTES))
        assertFalse(LabLogPolicy.acceptsEntry(LabLogPolicy.MAX_BYTES + 1))
    }
    @Test fun rotationBoundary() {
        assertFalse(LabLogPolicy.shouldRotate(LabLogPolicy.MAX_BYTES - 1, 1))
        assertTrue(LabLogPolicy.shouldRotate(LabLogPolicy.MAX_BYTES, 1))
        assertTrue(LabLogPolicy.shouldRotate(Long.MAX_VALUE, 1))
        assertFalse(LabLogPolicy.shouldRotate(0, LabLogPolicy.MAX_BYTES+1))
    }
}
