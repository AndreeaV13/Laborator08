package ro.pub.cs.systems.eim.lab08.calculatorwebservice.network

import android.os.AsyncTask
import android.util.Log
import android.widget.TextView
import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.OperationsDatabaseHelper
import java.io.IOException

class CalculatorWebServiceAsyncTask(private val resultTextView: TextView) : AsyncTask<String, Void, String>() {

    // luăm contextul acum, pe thread-ul principal (nu din doInBackground)
    private val appContext = resultTextView.context.applicationContext

    // rulează pe un THREAD SECUNDAR (aici ai voie la rețea)
    override fun doInBackground(vararg params: String?): String? {
        val operator1 = params[0] ?: ""
        val operator2 = params[1] ?: ""
        val operation = params[2] ?: ""
        val method = params[3]?.toInt() ?: Constants.GET_OPERATION

        // 0. câmp gol -> mesaj de eroare
        if (operator1.isEmpty() || operator2.isEmpty()) {
            return Constants.ERROR_MESSAGE_EMPTY
        }

        // "poștașul"
        val client = OkHttpClient()

        val request = if (method == Constants.GET_OPERATION) {
            // 1. GET: parametrii merg în URL -> ...expr_get.php?operation=times&t1=9&t2=2
            val url = Constants.GET_WEB_SERVICE_ADDRESS.toHttpUrl().newBuilder()
                .addQueryParameter(Constants.OPERATION_ATTRIBUTE, operation)
                .addQueryParameter(Constants.OPERATOR1_ATTRIBUTE, operator1)
                .addQueryParameter(Constants.OPERATOR2_ATTRIBUTE, operator2)
                .build()
            Request.Builder().url(url).build()
        } else {
            // 2. POST: parametrii merg în corpul cererii (ca un formular)
            val formBody = FormBody.Builder()
                .add(Constants.OPERATION_ATTRIBUTE, operation)
                .add(Constants.OPERATOR1_ATTRIBUTE, operator1)
                .add(Constants.OPERATOR2_ATTRIBUTE, operator2)
                .build()
            Request.Builder().url(Constants.POST_WEB_SERVICE_ADDRESS).post(formBody).build()
        }

        // 3. trimitem cererea și citim răspunsul
        return try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val result = response.body?.string()?.trim() ?: ""
                    Log.i(Constants.TAG, "Rezultat: $result")

                    // ===== Ex 4: salvăm operația în baza de date =====
                    val methodName = if (method == Constants.GET_OPERATION) "GET" else "POST"
                    OperationsDatabaseHelper(appContext)
                        .insertOperation(operator1, operator2, operation, methodName, result)

                    result
                } else {
                    "Eroare HTTP: ${response.code}"
                }
            }
        } catch (e: IOException) {
            Log.e(Constants.TAG, "Cererea a eșuat: ${e.message}")
            "Eroare: ${e.message}"
        }
    }

    // rulează pe THREAD-UL PRINCIPAL (aici ai voie la UI)
    override fun onPostExecute(result: String?) {
        resultTextView.text = result
    }
}