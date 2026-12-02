package ro.pub.cs.systems.eim.lab08.calculatorwebservice.general

// un "rând" din tabel
data class OperationRecord(
    val id: Long,
    val operator1: String,
    val operator2: String,
    val operation: String,
    val method: String,
    val result: String,
    val timestamp: Long
)