package com.example.practica_mysql

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONObject

class ClienteActivity : AppCompatActivity() {

    private lateinit var etNombre: EditText
    private lateinit var etDireccion: EditText
    private lateinit var etTelefono: EditText
    private lateinit var tvResultado: TextView
    private lateinit var btnRegistrar: Button
    private lateinit var btnEliminar: Button
    private lateinit var btnEditar: Button

    private lateinit var requestQueue: RequestQueue
    private var ipServidor: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cliente)

        // Vincular vistas
        etNombre = findViewById(R.id.etNombre)
        etDireccion = findViewById(R.id.Direccion)
        etTelefono = findViewById(R.id.telefono)
        tvResultado = findViewById(R.id.tvResultado)
        btnRegistrar = findViewById(R.id.btnRegistrarCliente)
        btnEliminar = findViewById(R.id.btnEliminarCliente)
        btnEditar = findViewById(R.id.btnEditarCliente)

        // Obtener IP desde el menú
        ipServidor = intent.getStringExtra("ip_servidor")

        // Inicializar cola de peticiones
        requestQueue = Volley.newRequestQueue(this)

        // Cargar lista de clientes al iniciar
        mostrarClientes()

        // Botón Registrar
        btnRegistrar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val direccion = etDireccion.text.toString().trim()
            val telefono = etTelefono.text.toString().trim()

            if (nombre.isEmpty() || direccion.isEmpty() || telefono.isEmpty()) {
                Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show()
            } else {
                registrarCliente(nombre, direccion, telefono)
            }
        }

        // Botón Eliminar
        btnEliminar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            if (nombre.isEmpty()) {
                Toast.makeText(this, "Ingrese el nombre del cliente a eliminar", Toast.LENGTH_SHORT).show()
            } else {
                eliminarCliente(nombre)
            }
        }

        // Botón Editar
        btnEditar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val direccion = etDireccion.text.toString().trim()
            val telefono = etTelefono.text.toString().trim()

            if (nombre.isEmpty() || direccion.isEmpty() || telefono.isEmpty()) {
                Toast.makeText(this, "Complete todos los campos para editar", Toast.LENGTH_SHORT).show()
            } else {
                editarCliente(nombre, direccion, telefono)
            }
        }
    }

    private fun registrarCliente(nombre: String, direccion: String, telefono: String) {
        val url = "http://$ipServidor/negocioxy/cliente/insertar_cliente.php"
        val stringRequest = object : StringRequest(
            Method.POST, url,
            { response ->
                Toast.makeText(this, response, Toast.LENGTH_SHORT).show()
                mostrarClientes()
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["nombre"] = nombre
                params["direccion"] = direccion
                params["telefono"] = telefono
                return params
            }
        }
        requestQueue.add(stringRequest)
    }

    private fun eliminarCliente(nombre: String) {
        val url = "http://$ipServidor/negocioxy/cliente/eliminar_cliente.php"
        val stringRequest = object : StringRequest(
            Method.POST, url,
            { response ->
                Toast.makeText(this, response, Toast.LENGTH_SHORT).show()
                mostrarClientes()
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["nombre"] = nombre
                return params
            }
        }
        requestQueue.add(stringRequest)
    }

    private fun editarCliente(nombre: String, direccion: String, telefono: String) {
        val url = "http://$ipServidor/negocioxy/cliente/editar_cliente.php"
        val stringRequest = object : StringRequest(
            Method.POST, url,
            { response ->
                Toast.makeText(this, response, Toast.LENGTH_SHORT).show()
                mostrarClientes()
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["nombre"] = nombre
                params["direccion"] = direccion
                params["telefono"] = telefono
                return params
            }
        }
        requestQueue.add(stringRequest)
    }

    private fun mostrarClientes() {
        val url = "http://$ipServidor/negocioxy/cliente/mostrar_cliente.php"
        val jsonArrayRequest = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                mostrarEnTextView(response)
            },
            { error ->
                tvResultado.text = "Error al cargar datos: ${error.message}"
            }
        )
        requestQueue.add(jsonArrayRequest)
    }

    private fun mostrarEnTextView(response: JSONArray) {
        val sb = StringBuilder()
        for (i in 0 until response.length()) {
            val cliente: JSONObject = response.getJSONObject(i)
            sb.append("👤 Nombre: ${cliente.getString("nombre")}\n")
            sb.append("🏠 Dirección: ${cliente.getString("direccion")}\n")
            sb.append("📞 Teléfono: ${cliente.getString("telefono")}\n\n")
        }
        tvResultado.text = sb.toString()
    }
}
