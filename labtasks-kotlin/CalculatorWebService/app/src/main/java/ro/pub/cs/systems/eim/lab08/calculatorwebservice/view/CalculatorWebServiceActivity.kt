package ro.pub.cs.systems.eim.lab08.calculatorwebservice.view

import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.R
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.OperationsDatabaseHelper
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.network.CalculatorWebServiceAsyncTask
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CalculatorWebServiceActivity : AppCompatActivity() {

    private lateinit var operator1EditText: EditText
    private lateinit var operator2EditText: EditText
    private lateinit var resultTextView: TextView
    private lateinit var operationSpinner: Spinner
    private lateinit var methodSpinner: Spinner
    private lateinit var quoteTextView: TextView            // Ex 3

    // "ospătarul" care duce rezultatul în UI (Ex 3)
    private val mainHandler = Handler(Looper.getMainLooper())

    private val displayResultButtonClickListener = object : View.OnClickListener {
        override fun onClick(view: View) {
            val operator1 = operator1EditText.text.toString()
            val operator2 = operator2EditText.text.toString()
            val operation = operationSpinner.selectedItem.toString()
            val method = methodSpinner.selectedItemPosition.toString()

            val calculatorWebServiceAsyncTask = CalculatorWebServiceAsyncTask(resultTextView)
            calculatorWebServiceAsyncTask.execute(operator1, operator2, operation, method)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContentView(R.layout.activity_calculator_web_service)

        val rootLayout = findViewById<View>(R.id.root_layout)
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom)
            WindowInsetsCompat.CONSUMED
        }

        operator1EditText = findViewById(R.id.operator1_edit_text)
        operator2EditText = findViewById(R.id.operator2_edit_text)
        resultTextView = findViewById(R.id.result_text_view)
        operationSpinner = findViewById(R.id.operation_spinner)
        methodSpinner = findViewById(R.id.method_spinner)
        val displayResultButton: Button = findViewById(R.id.display_result_button)
        displayResultButton.setOnClickListener(displayResultButtonClickListener)

        // ===== Ex 3: citatul =====
        quoteTextView = findViewById(R.id.quote_text_view)
        val quoteButton: Button = findViewById(R.id.quote_button)
        quoteButton.setOnClickListener { fetchQuote() }

        // ===== Ex 4: istoricul =====
        val historyButton: Button = findViewById(R.id.history_button)
        historyButton.setOnClickListener { showHistoryInLogcat() }
    }

    // Ex 3: GET la dummyjson -> JSON -> primul citat
    private fun fetchQuote() {
        Thread {
            val text = try {
                val client = OkHttpClient()
                val request = Request.Builder().url(Constants.QUOTES_WEB_SERVICE_ADDRESS).build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        "Eroare HTTP: ${response.code}"
                    } else {
                        // { "quotes": [ { "id":1, "quote":"...", "author":"..." }, ... ] }
                        val json = JSONObject(response.body!!.string())
                        val quotes = json.getJSONArray("quotes")       // lista [ ]
                        val first = quotes.getJSONObject(0)            // primul { }
                        "\"${first.getString("quote")}\"\n— ${first.getString("author")}"
                    }
                }
            } catch (e: Exception) {
                Log.e(Constants.TAG, "Citatul nu a putut fi luat: ${e.message}")
                "Eroare: ${e.message}"
            }
            mainHandler.post { quoteTextView.text = text }   // înapoi pe UI
        }.start()
    }

    // Ex 4: citește tot din baza de date și scrie în Logcat
    private fun showHistoryInLogcat() {
        val operations = OperationsDatabaseHelper(this).getAllOperations()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

        Log.d(Constants.TAG, "========== OPERATIONS HISTORY ==========")
        if (operations.isEmpty()) {
            Log.d(Constants.TAG, "No operations found in database.")
        } else {
            operations.forEachIndexed { index, op ->
                Log.d(Constants.TAG, "#${index + 1}: ${op.operator1} ${op.operation} ${op.operator2} = ${op.result}" +
                        "  [${op.method}, ${dateFormat.format(Date(op.timestamp))}]")
            }
        }
        Log.d(Constants.TAG, "========================================")
    }
}