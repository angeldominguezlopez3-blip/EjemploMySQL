package com.example.ejemplomysql

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONObject
import java.util.HashMap

class MainActivity : AppCompatActivity() {
    lateinit var ed1: EditText
    lateinit var ed2: EditText
    lateinit var ed3: EditText
    lateinit var ed4: EditText
    lateinit var bt1: Button
    lateinit var bt2: Button
    lateinit var bt3: Button
    lateinit var bt4: Button
    lateinit var arregloJSON: JSONArray
    lateinit var objJSON: JSONObject
    var url: String = "http://192.168.15.28/bdescuela/" //192.168.1.72 URL de mi casa
    private lateinit var requestQueue: com.android.volley.RequestQueue

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        ed1 = findViewById(R.id.edittext1)
        ed2 = findViewById(R.id.edittext2)
        ed3 = findViewById(R.id.edittext3)
        ed4 = findViewById(R.id.edittext4)
        bt1 = findViewById(R.id.button1)
        bt2 = findViewById(R.id.button2)
        bt3 = findViewById(R.id.button3)
        bt4 = findViewById(R.id.button4)

        bt1.setOnClickListener {
            guardarAlumno()
        }
        bt2.setOnClickListener {
            consultarAlumno()
        }
        bt3.setOnClickListener {
            actualizarAlumno()
        }
        bt4.setOnClickListener {
            eliminarAlumno()
        }
    }

    private fun guardarAlumno() {
        // Validar campos vacíos
        if (ed1.text.isEmpty() || ed2.text.isEmpty() || ed3.text.isEmpty() || ed4.text.isEmpty()) {
            Toast.makeText(this, "Todos los campos son requeridos", Toast.LENGTH_SHORT).show()
            return
        }

        requestQueue = Volley.newRequestQueue(this)

        val stringRequest = object : StringRequest(
            Request.Method.POST, "${url}guardar.php",
            Response.Listener { response ->
                Toast.makeText(this, "Respuesta: $response", Toast.LENGTH_LONG).show()
                if (response.contains("exitosamente")) {
                    ed1.text.clear()
                    ed2.text.clear()
                    ed3.text.clear()
                    ed4.text.clear()
                }
            },
            Response.ErrorListener { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }) {

            override fun getParams(): MutableMap<String, String> {
                val parametros = HashMap<String, String>()
                parametros["matr"] = ed1.text.toString()
                parametros["nom"] = ed2.text.toString()
                parametros["carr"] = ed3.text.toString()
                parametros["tel"] = ed4.text.toString()
                return parametros
            }

            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                headers["User-Agent"] = "Mozilla/5.0"
                return headers
            }
        }
        requestQueue.add(stringRequest)
    }

    private fun consultarAlumno() {
        if (ed1.text.isEmpty()) {
            Toast.makeText(this, "La matrícula es requerida", Toast.LENGTH_SHORT).show()
            return
        }

        requestQueue = Volley.newRequestQueue(this)

        val stringRequest = object : StringRequest(Request.Method.POST, "${url}consultar.php",
            Response.Listener { response ->
                try {
                    objJSON = JSONObject(response)
                    arregloJSON = objJSON.getJSONArray("alumno")

                    // Verificar si hay resultados
                    if (arregloJSON.length() > 0) {
                        val alumno = arregloJSON.getJSONObject(0)
                        ed2.setText(alumno.getString("nombre"))
                        ed3.setText(alumno.getString("carrera"))
                        ed4.setText(alumno.getString("telefono"))
                        Toast.makeText(this, "Alumno encontrado", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "No se encontró el alumno", Toast.LENGTH_SHORT).show()
                        // Limpiar campos si no hay resultados
                        ed2.text.clear()
                        ed3.text.clear()
                        ed4.text.clear()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al procesar los datos: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            Response.ErrorListener { error ->
                Toast.makeText(this, "Error de conexión: ${error.message}", Toast.LENGTH_LONG).show()
            }) {

            override fun getParams(): MutableMap<String, String> {
                val parametros = HashMap<String, String>()
                parametros["matr"] = ed1.text.toString()
                return parametros
            }

            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                headers["User-Agent"] = "Mozilla/5.0"
                return headers
            }
        }
        requestQueue.add(stringRequest)
    }

    private fun actualizarAlumno() {
        if (ed1.text.isEmpty() || ed2.text.isEmpty() || ed3.text.isEmpty() || ed4.text.isEmpty()) {
            Toast.makeText(this, "Todos los campos son requeridos", Toast.LENGTH_SHORT).show()
            return
        }

        requestQueue = Volley.newRequestQueue(this)

        val stringRequest = object : StringRequest(Request.Method.POST, "${url}actualizar.php",
            Response.Listener { response ->
                Toast.makeText(this, "Alumno actualizado correctamente", Toast.LENGTH_SHORT).show()
            },
            Response.ErrorListener { error ->
                Toast.makeText(this, "Error de conexión: ${error.message}", Toast.LENGTH_LONG).show()
            }) {

            override fun getParams(): MutableMap<String, String> {
                val parametros = HashMap<String, String>()
                parametros["matr"] = ed1.text.toString()
                parametros["nom"] = ed2.text.toString()
                parametros["carr"] = ed3.text.toString()
                parametros["tel"] = ed4.text.toString()
                return parametros
            }

            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                headers["User-Agent"] = "Mozilla/5.0"
                return headers
            }
        }
        requestQueue.add(stringRequest)
    }

    private fun eliminarAlumno() {
        if (ed1.text.isEmpty()) {
            Toast.makeText(this, "La matrícula es requerida", Toast.LENGTH_SHORT).show()
            return
        }

        requestQueue = Volley.newRequestQueue(this)

        val stringRequest = object : StringRequest(Request.Method.POST, "${url}eliminar.php",
            Response.Listener { response ->
                Toast.makeText(this, "Alumno eliminado correctamente", Toast.LENGTH_SHORT).show()
                // Limpiar campos después de eliminar
                ed1.text.clear()
                ed2.text.clear()
                ed3.text.clear()
                ed4.text.clear()
            },
            Response.ErrorListener { error ->
                Toast.makeText(this, "Error de conexión: ${error.message}", Toast.LENGTH_LONG).show()
            }) {

            override fun getParams(): MutableMap<String, String> {
                val parametros = HashMap<String, String>()
                parametros["matr"] = ed1.text.toString()
                return parametros
            }

            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                headers["User-Agent"] = "Mozilla/5.0"
                return headers
            }
        }
        requestQueue.add(stringRequest)
    }
}