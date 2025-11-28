package com.example.ejemplomysql

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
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

class MainActivity2 : AppCompatActivity() {
    lateinit var spn1: Spinner
    lateinit var spn2: Spinner
    lateinit var adaptadorMatriculas: ArrayAdapter<String>
    lateinit var adaptadorNombres: ArrayAdapter<String>
    lateinit var adaptadorProductos: ArrayAdapter<String>
    lateinit var arregloAlumnos: JSONArray
    lateinit var arregloProductos: JSONArray
    lateinit var objJSON: JSONObject
    var url: String = "http://192.168.15.185/bdescuela/"
    private lateinit var requestQueue: com.android.volley.RequestQueue

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main2)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        spn1 = findViewById(R.id.spinner1)
        spn2 = findViewById(R.id.spinner2)

        // Configurar adaptadores
        adaptadorMatriculas = ArrayAdapter<String>(this, android.R.layout.simple_spinner_item)
        adaptadorMatriculas.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spn1.adapter = adaptadorMatriculas

        adaptadorProductos = ArrayAdapter<String>(this, android.R.layout.simple_spinner_item)
        adaptadorProductos.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spn2.adapter = adaptadorProductos

        llenarSpinners()

        // Listener para spinner de matrículas
        spn1.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (::arregloAlumnos.isInitialized && position < arregloAlumnos.length()) {
                    val nombre = arregloAlumnos.getJSONObject(position).getString("nombre")
                    Toast.makeText(
                        this@MainActivity2,
                        "Alumno: $nombre",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Listener para spinner de productos
        spn2.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (::arregloProductos.isInitialized && position < arregloProductos.length()) {
                    val producto = arregloProductos.getJSONObject(position).getString("ProductName")
                    Toast.makeText(
                        this@MainActivity2,
                        "Producto: $producto",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun llenarSpinners() {
        requestQueue = Volley.newRequestQueue(this)

        val stringRequest = object : StringRequest(
            Request.Method.POST, "${url}llenarAlumnosA.php",
            Response.Listener { response ->
                try {
                    Toast.makeText(this, "Respuesta del servidor: ${response.length} caracteres", Toast.LENGTH_LONG).show()

                    objJSON = JSONObject(response)

                    // Llenar spinner de alumnos (matrículas)
                    if (objJSON.has("alumnos")) {
                        arregloAlumnos = objJSON.getJSONArray("alumnos")
                        Toast.makeText(this, "Alumnos encontrados: ${arregloAlumnos.length()}", Toast.LENGTH_LONG).show()

                        adaptadorMatriculas.clear()

                        for (i in 0 until arregloAlumnos.length()) {
                            val matricula = arregloAlumnos.getJSONObject(i).getString("matricula")
                            adaptadorMatriculas.add(matricula)
                        }
                        adaptadorMatriculas.notifyDataSetChanged()
                        Toast.makeText(this, "Spinner 1 cargado con ${adaptadorMatriculas.count} elementos", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "No se encontró la clave 'alumnos'", Toast.LENGTH_LONG).show()
                    }

                    // Llenar spinner de productos
                    if (objJSON.has("productos")) {
                        arregloProductos = objJSON.getJSONArray("productos")
                        Toast.makeText(this, "Productos encontrados: ${arregloProductos.length()}", Toast.LENGTH_LONG).show()

                        adaptadorProductos.clear()

                        for (i in 0 until arregloProductos.length()) {
                            val producto = arregloProductos.getJSONObject(i).getString("ProductName")
                            adaptadorProductos.add(producto)
                        }
                        adaptadorProductos.notifyDataSetChanged()
                        Toast.makeText(this, "Spinner 2 cargado con ${adaptadorProductos.count} elementos", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "No se encontró la clave 'productos'", Toast.LENGTH_LONG).show()
                    }

                } catch (e: Exception) {
                    Toast.makeText(this, "Error al procesar JSON: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            Response.ErrorListener { error ->
                Toast.makeText(this, "Error de conexión: ${error.message}", Toast.LENGTH_LONG).show()
            }) {

            override fun getParams(): MutableMap<String, String> {
                val parametros = HashMap<String, String>()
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