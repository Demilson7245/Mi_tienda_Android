package com.example.practica_mysql

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

class ProductoActivity : AppCompatActivity() {

    private lateinit var etNombreProducto: EditText
    private lateinit var etPrecio: EditText
    private lateinit var etStock: EditText
    private lateinit var spinnerCategoria: Spinner
    private lateinit var tvResultadoProducto: TextView
    private lateinit var btnRegistrar: Button
    private lateinit var btnEditar: Button
    private lateinit var btnEliminar: Button

    private var listaCategorias = mutableListOf<String>()
    private var listaIdCategorias = mutableListOf<Int>()
    private var idCategoriaSeleccionada: Int = -1

    private lateinit var ipServidor: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_producto)

        // ✅ Obtener la IP enviada desde el menú principal
        ipServidor = intent.getStringExtra("ip_servidor") ?: ""

        // Referencias a los elementos del layout
        etNombreProducto = findViewById(R.id.etNombreProducto)
        etPrecio = findViewById(R.id.etPrecio)
        etStock = findViewById(R.id.etStock)
        spinnerCategoria = findViewById(R.id.spinnerCategoria)
        tvResultadoProducto = findViewById(R.id.tvResultadoProducto)
        btnRegistrar = findViewById(R.id.btnRegistrarProducto)
        btnEditar = findViewById(R.id.btnEditarProducto)
        btnEliminar = findViewById(R.id.btnEliminarProducto)

        // Cargar las categorías desde la BD
        cargarCategorias()

        spinnerCategoria.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long
            ) {
                idCategoriaSeleccionada = listaIdCategorias[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Acciones de botones
        btnRegistrar.setOnClickListener { registrarProducto() }
        btnEditar.setOnClickListener { editarProducto() }
        btnEliminar.setOnClickListener { eliminarProducto() }

        // Mostrar productos existentes
        mostrarProductos()
    }

    private fun cargarCategorias() {
        val url = "http://$ipServidor/negocioxy/categoria/mostrar_categoria.php"
        val queue = Volley.newRequestQueue(this)

        val request = JsonArrayRequest(Request.Method.GET, url, null,
            { response ->
                listaCategorias.clear()
                listaIdCategorias.clear()

                for (i in 0 until response.length()) {
                    val categoria = response.getJSONObject(i)
                    val id = categoria.getInt("id")
                    val nombre = categoria.getString("nombre")

                    listaIdCategorias.add(id)
                    listaCategorias.add(nombre)
                }

                val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, listaCategorias)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerCategoria.adapter = adapter
            },
            { error ->
                Toast.makeText(this, "Error al cargar categorías: $error", Toast.LENGTH_LONG).show()
            }
        )
        queue.add(request)
    }

    private fun registrarProducto() {
        val nombre = etNombreProducto.text.toString().trim()
        val precio = etPrecio.text.toString().trim()
        val stock = etStock.text.toString().trim()

        if (nombre.isEmpty() || precio.isEmpty() || stock.isEmpty() || idCategoriaSeleccionada == -1) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "http://$ipServidor/negocioxy/producto/insertar_producto.php"
        val queue = Volley.newRequestQueue(this)

        val stringRequest = object : StringRequest(Method.POST, url,
            { response ->
                Toast.makeText(this, response, Toast.LENGTH_SHORT).show()
                mostrarProductos()
            },
            { error ->
                Toast.makeText(this, "Error: $error", Toast.LENGTH_LONG).show()
            }) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "nombre" to nombre,
                    "precio" to precio,
                    "stock" to stock,
                    "id_categoria" to idCategoriaSeleccionada.toString()
                )
            }
        }
        queue.add(stringRequest)
    }

    private fun editarProducto() {
        val nombre = etNombreProducto.text.toString().trim()
        val precio = etPrecio.text.toString().trim()
        val stock = etStock.text.toString().trim()

        if (nombre.isEmpty()) {
            Toast.makeText(this, "Ingresa el nombre del producto a editar", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "http://$ipServidor/negocioxy/producto/editar_producto.php"
        val queue = Volley.newRequestQueue(this)

        val request = object : StringRequest(Method.POST, url,
            { response ->
                Toast.makeText(this, response, Toast.LENGTH_SHORT).show()
                mostrarProductos()
            },
            { error ->
                Toast.makeText(this, "Error: $error", Toast.LENGTH_LONG).show()
            }) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "nombre" to nombre,
                    "precio" to precio,
                    "stock" to stock,
                    "id_categoria" to idCategoriaSeleccionada.toString()
                )
            }
        }
        queue.add(request)
    }

    private fun eliminarProducto() {
        val nombre = etNombreProducto.text.toString().trim()
        if (nombre.isEmpty()) {
            Toast.makeText(this, "Ingresa el nombre del producto a eliminar", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "http://$ipServidor/negocioxy/producto/eliminar_producto.php"
        val queue = Volley.newRequestQueue(this)
        val request = object : StringRequest(Method.POST, url,
            { response ->
                Toast.makeText(this, response, Toast.LENGTH_SHORT).show()
                mostrarProductos()
            },
            { error ->
                Toast.makeText(this, "Error: $error", Toast.LENGTH_LONG).show()
            }) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf("nombre" to nombre)
            }
        }
        queue.add(request)
    }

    private fun mostrarProductos() {
        val url = "http://$ipServidor/negocioxy/producto/mostrar_producto.php"
        val queue = Volley.newRequestQueue(this)
        val request = JsonArrayRequest(Request.Method.GET, url, null,
            { response: JSONArray ->
                val sb = StringBuilder()
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    sb.append("🛍️ Producto: ${obj.getString("nombre")}\n")
                    sb.append("💲 Precio: ${obj.getDouble("precio")}\n")
                    sb.append("📦 Stock: ${obj.getInt("stock")}\n")
                    sb.append("🏷️ Categoría: ${obj.getString("categoria")}\n\n")
                }
                tvResultadoProducto.text = sb.toString()
            },
            { error ->
                tvResultadoProducto.text = "Error al mostrar productos: ${error.message}"
            }
        )
        queue.add(request)
    }
}
