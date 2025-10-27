package com.example.practica_mysql

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONObject

class CategoriaActivity : AppCompatActivity() {

    private lateinit var etNombreCategoria: EditText
    private lateinit var etDescripcionCategoria: EditText
    private lateinit var tvResultadoCategoria: TextView
    private lateinit var btnAgregarCategoria: Button
    private lateinit var btnEliminarCategoria: Button
    private lateinit var btnEditarCategoria: Button

    private var ipServidor: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_categoria)

        // ✅ Obtener la IP enviada desde el menú principal
        ipServidor = intent.getStringExtra("ip_servidor") ?: ""

        // 🔹 Referencias a los elementos del XML
        etNombreCategoria = findViewById(R.id.etNombreCategoria)
        etDescripcionCategoria = findViewById(R.id.etDescripcionCategoria)
        tvResultadoCategoria = findViewById(R.id.tvResultadoCategoria)
        btnAgregarCategoria = findViewById(R.id.btnAgregarCategoria)
        btnEliminarCategoria = findViewById(R.id.btnEliminarCategoria)
        btnEditarCategoria = findViewById(R.id.btnEditarCategoria)

        // 🔹 Acciones de los botones
        btnAgregarCategoria.setOnClickListener { agregarCategoria() }
        btnEliminarCategoria.setOnClickListener { eliminarCategoria() }
        btnEditarCategoria.setOnClickListener { editarCategoria() }

        // Mostrar al inicio
        mostrarCategorias()
    }

    private fun agregarCategoria() {
        val nombre = etNombreCategoria.text.toString()
        val descripcion = etDescripcionCategoria.text.toString()

        if (nombre.isEmpty() || descripcion.isEmpty()) {
            Toast.makeText(this, "⚠️ Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "http://$ipServidor/negocioxy/categoria/registrar_categoria.php"
        val queue = Volley.newRequestQueue(this)

        val request = object : StringRequest(Method.POST, url,
            { response ->
                Toast.makeText(this, response, Toast.LENGTH_SHORT).show()
                mostrarCategorias()
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "nombre" to nombre,
                    "descripcion" to descripcion
                )
            }
        }
        queue.add(request)
    }

    private fun eliminarCategoria() {
        val nombre = etNombreCategoria.text.toString()
        if (nombre.isEmpty()) {
            Toast.makeText(this, "⚠️ Escribe el nombre de la categoría a eliminar", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "http://$ipServidor/negocioxy/categoria/eliminar_categoria.php"
        val queue = Volley.newRequestQueue(this)

        val request = object : StringRequest(Method.POST, url,
            { response ->
                Toast.makeText(this, response, Toast.LENGTH_SHORT).show()
                mostrarCategorias()
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf("nombre" to nombre)
            }
        }
        queue.add(request)
    }

    private fun editarCategoria() {
        val nombre = etNombreCategoria.text.toString()
        val descripcion = etDescripcionCategoria.text.toString()

        if (nombre.isEmpty() || descripcion.isEmpty()) {
            Toast.makeText(this, "⚠️ Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "http://$ipServidor/negocioxy/categoria/editar_categoria.php"
        val queue = Volley.newRequestQueue(this)

        val request = object : StringRequest(Method.POST, url,
            { response ->
                Toast.makeText(this, response, Toast.LENGTH_SHORT).show()
                mostrarCategorias()
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "nombre" to nombre,
                    "descripcion" to descripcion
                )
            }
        }
        queue.add(request)
    }

    private fun mostrarCategorias() {
        val url = "http://$ipServidor/negocioxy/categoria/mostrar_cat.php"
        val queue = Volley.newRequestQueue(this)

        val jsonArrayRequest = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response: JSONArray ->
                var resultado = ""
                for (i in 0 until response.length()) {
                    val categoria: JSONObject = response.getJSONObject(i)
                    resultado += "🏷 Nombre: ${categoria.getString("nombre")}\n" +
                            "📝 Descripción: ${categoria.getString("descripcion")}\n\n"
                }
                tvResultadoCategoria.text = resultado
            },
            { error ->
                tvResultadoCategoria.text = "Error al cargar: ${error.message}"
            }
        )
        queue.add(jsonArrayRequest)
    }
}
