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

class ProveedorActivity : AppCompatActivity() {

    private lateinit var etNombreProveedor: EditText
    private lateinit var etDireccionProveedor: EditText
    private lateinit var etTelefonoProveedor: EditText
    private lateinit var etWebProveedor: EditText
    private lateinit var tvResultadoProveedor: TextView
    private lateinit var btnAgregarProveedor: Button
    private lateinit var btnEliminarProveedor: Button
    private lateinit var btnEditarProveedor: Button

    private var ipServidor: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_proveedor)

        // ✅ Obtener la IP enviada desde el menú principal
        ipServidor = intent.getStringExtra("ip_servidor") ?: ""

        // 🔹 Referencias a los elementos del XML
        etNombreProveedor = findViewById(R.id.etNombreProveedor)
        etDireccionProveedor = findViewById(R.id.etDireccionProveedor)
        etTelefonoProveedor = findViewById(R.id.etTelefonoProveedor)
        etWebProveedor = findViewById(R.id.etWebProveedor)
        tvResultadoProveedor = findViewById(R.id.tvResultadoProveedor)
        btnAgregarProveedor = findViewById(R.id.btnAgregarProveedor)
        btnEliminarProveedor = findViewById(R.id.btnEliminarProveedor)
        btnEditarProveedor = findViewById(R.id.btnEditarProveedor)

        // 🔹 Acciones de los botones
        btnAgregarProveedor.setOnClickListener { agregarProveedor() }
        btnEliminarProveedor.setOnClickListener { eliminarProveedor() }
        btnEditarProveedor.setOnClickListener { editarProveedor() }

        // Mostrar al inicio
        mostrarProveedores()
    }

    private fun agregarProveedor() {
        val nombre = etNombreProveedor.text.toString()
        val direccion = etDireccionProveedor.text.toString()
        val telefono = etTelefonoProveedor.text.toString()
        val web = etWebProveedor.text.toString()

        if (nombre.isEmpty() || direccion.isEmpty() || telefono.isEmpty() || web.isEmpty()) {
            Toast.makeText(this, "⚠️ Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "http://$ipServidor/negocioxy/proveedor/registrar_proveedor.php"
        val queue = Volley.newRequestQueue(this)

        val resultadoPost = object : StringRequest(Method.POST, url,
            { response ->
                Toast.makeText(this, response, Toast.LENGTH_SHORT).show()
                mostrarProveedores()
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "nombre" to nombre,
                    "direccion" to direccion,
                    "telefono" to telefono,
                    "web" to web
                )
            }
        }
        queue.add(resultadoPost)
    }

    private fun eliminarProveedor() {
        val nombre = etNombreProveedor.text.toString()
        if (nombre.isEmpty()) {
            Toast.makeText(this, "⚠️ Escribe el nombre del proveedor a eliminar", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "http://$ipServidor/negocioxy/proveedor/eliminar_proveedor.php"
        val queue = Volley.newRequestQueue(this)

        val resultadoPost = object : StringRequest(Method.POST, url,
            { response ->
                Toast.makeText(this, response, Toast.LENGTH_SHORT).show()
                mostrarProveedores()
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf("nombre" to nombre)
            }
        }
        queue.add(resultadoPost)
    }

    private fun editarProveedor() {
        val nombre = etNombreProveedor.text.toString()
        val direccion = etDireccionProveedor.text.toString()
        val telefono = etTelefonoProveedor.text.toString()
        val web = etWebProveedor.text.toString()

        if (nombre.isEmpty()) {
            Toast.makeText(this, "⚠️ Escribe el nombre del proveedor a editar", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "http://$ipServidor/negocioxy/proveedor/editar_proveedor.php"
        val queue = Volley.newRequestQueue(this)

        val resultadoPost = object : StringRequest(Method.POST, url,
            { response ->
                Toast.makeText(this, response, Toast.LENGTH_SHORT).show()
                mostrarProveedores()
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "nombre" to nombre,
                    "direccion" to direccion,
                    "telefono" to telefono,
                    "web" to web
                )
            }
        }
        queue.add(resultadoPost)
    }

    private fun mostrarProveedores() {
        val url = "http://$ipServidor/negocioxy/proveedor/mostrar_proveedor.php"
        val queue = Volley.newRequestQueue(this)

        val jsonArrayRequest = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response: JSONArray ->
                var resultado = ""
                for (i in 0 until response.length()) {
                    val proveedor: JSONObject = response.getJSONObject(i)
                    resultado += "🏢 Nombre: ${proveedor.getString("nombre")}\n" +
                            "📍 Dirección: ${proveedor.getString("direccion")}\n" +
                            "📞 Teléfono: ${proveedor.getString("telefono")}\n" +
                            "🌐 Web: ${proveedor.getString("web")}\n\n"
                }
                tvResultadoProveedor.text = resultado
            },
            { error ->
                tvResultadoProveedor.text = "Error al cargar: ${error.message}"
            }
        )
        queue.add(jsonArrayRequest)
    }
}
