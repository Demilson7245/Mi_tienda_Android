package com.example.practica_mysql

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject


class VentaActivity : AppCompatActivity() {

    private lateinit var spinnerClientes: Spinner
    private lateinit var spinnerProductos: Spinner
    private lateinit var etPrecio: EditText
    private lateinit var etCantidad: EditText
    private lateinit var etSubtotal: EditText
    private lateinit var btnRegistrar: Button
    private lateinit var btnEliminar: Button
    private lateinit var btnEditar: Button
    private lateinit var listViewVentas: ListView

    private var ipServidor: String = ""
    private val clientesList = mutableListOf<JSONObject>()
    private val productosList = mutableListOf<JSONObject>()
    private val ventasList = mutableListOf<JSONObject>()

    private var ventaSeleccionada: JSONObject? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_venta)

        ipServidor = intent.getStringExtra("ip_servidor") ?: ""

        spinnerClientes = findViewById(R.id.spinnerClientes)
        spinnerProductos = findViewById(R.id.spinnerProductos)
        etPrecio = findViewById(R.id.etPrecio)
        etCantidad = findViewById(R.id.etCantidad)
        etSubtotal = findViewById(R.id.etSubtotal)
        btnRegistrar = findViewById(R.id.btnRegistrarProducto)
        btnEliminar = findViewById(R.id.btnEliminarProducto)
        btnEditar = findViewById(R.id.btnEditarProducto)
        listViewVentas = findViewById(R.id.listViewVentas)

        cargarClientes()
        cargarProductos()
        mostrarVentas()

        spinnerProductos.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                val producto = productosList[position]
                etPrecio.setText(producto.getDouble("precio").toString())
                calcularSubtotal()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        etCantidad.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { calcularSubtotal() }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnRegistrar.setOnClickListener { registrarVenta() }
        btnEliminar.setOnClickListener { eliminarVenta() }
        btnEditar.setOnClickListener { editarVenta() }

        listViewVentas.setOnItemClickListener { _, _, position, _ ->
            ventaSeleccionada = ventasList[position]

            val clienteNombre = ventaSeleccionada!!.getString("cliente_nombre")
            val productoNombre = ventaSeleccionada!!.getString("producto_nombre")
            val cantidad = ventaSeleccionada!!.getDouble("cantidad")
            val precio = ventaSeleccionada!!.getDouble("producto_precio")

            spinnerClientes.setSelection(clientesList.indexOfFirst { it.getString("nombre") == clienteNombre })
            spinnerProductos.setSelection(productosList.indexOfFirst { it.getString("nombre") == productoNombre })
            etCantidad.setText(cantidad.toString())
            etPrecio.setText(precio.toString())
            calcularSubtotal()
        }
    }

    private fun calcularSubtotal() {
        val precio = etPrecio.text.toString().toDoubleOrNull() ?: 0.0
        val cantidad = etCantidad.text.toString().toDoubleOrNull() ?: 0.0
        etSubtotal.setText((precio * cantidad).toString())
    }

    private fun cargarClientes() {
        val url = "http://$ipServidor/negocioxy/venta/mostrar_clientes.php"
        val queue = Volley.newRequestQueue(this)
        val request = JsonArrayRequest(Request.Method.GET, url, null,
            { response ->
                clientesList.clear()
                val nombres = mutableListOf<String>()
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    clientesList.add(obj)
                    nombres.add(obj.getString("nombre"))
                }
                spinnerClientes.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, nombres)
            },
            { error -> Toast.makeText(this, "Error al cargar clientes: ${error.message}", Toast.LENGTH_SHORT).show() }
        )
        queue.add(request)
    }

    private fun cargarProductos() {
        val url = "http://$ipServidor/negocioxy/venta/mostrar_productos.php"
        val queue = Volley.newRequestQueue(this)
        val request = JsonArrayRequest(Request.Method.GET, url, null,
            { response ->
                productosList.clear()
                val nombres = mutableListOf<String>()
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    productosList.add(obj)
                    nombres.add(obj.getString("nombre"))
                }
                spinnerProductos.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, nombres)
            },
            { error -> Toast.makeText(this, "Error al cargar productos: ${error.message}", Toast.LENGTH_SHORT).show() }
        )
        queue.add(request)
    }

    private fun registrarVenta() {
        // Obtener los IDs reales del cliente y producto seleccionados
        val clienteSeleccionado = clientesList[spinnerClientes.selectedItemPosition]
        val productoSeleccionado = productosList[spinnerProductos.selectedItemPosition]

        val clienteId = clienteSeleccionado.getInt("id") // ID real del cliente
        val productoId = productoSeleccionado.getInt("id") // ID real del producto
        val productoPrecio = productoSeleccionado.getDouble("precio")
        val cantidad = etCantidad.text.toString().toDoubleOrNull() ?: 0.0
        val subtotal = productoPrecio * cantidad

        // URL del servidor
        val url = "http://$ipServidor/negocioxy/venta/registrar_venta.php"

        val queue = Volley.newRequestQueue(this)
        val request = object : StringRequest(Method.POST, url,
            { response ->
                Toast.makeText(this, response, Toast.LENGTH_SHORT).show()
                mostrarVentas()
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                // Mandamos los IDs (no nombres)
                return mutableMapOf(
                    "cliente_id" to clienteId.toString(),
                    "producto_id" to productoId.toString(),
                    "producto_precio" to productoPrecio.toString(),
                    "cantidad" to cantidad.toString(),
                    "subtotal" to subtotal.toString()
                )
            }
        }
        queue.add(request)
    }


    private fun eliminarVenta() {
        if (ventaSeleccionada == null) { Toast.makeText(this, "Selecciona una venta primero", Toast.LENGTH_SHORT).show(); return }
        val id = ventaSeleccionada!!.getInt("id")
        val url = "http://$ipServidor/negocioxy/venta/eliminar_venta.php?id=$id"
        val queue = Volley.newRequestQueue(this)
        val request = StringRequest(Request.Method.GET, url,
            { response -> Toast.makeText(this, response, Toast.LENGTH_SHORT).show(); mostrarVentas() },
            { error -> Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show() }
        )
        queue.add(request)
    }

    private fun editarVenta() {
        if (ventaSeleccionada == null) { Toast.makeText(this, "Selecciona una venta primero", Toast.LENGTH_SHORT).show(); return }
        val id = ventaSeleccionada!!.getInt("id")
        val clienteNombre = clientesList[spinnerClientes.selectedItemPosition].getString("id")
        val producto = productosList[spinnerProductos.selectedItemPosition]
        val productoNombre = producto.getString("id")
        val productoPrecio = producto.getDouble("precio")
        val cantidad = etCantidad.text.toString().toDoubleOrNull() ?: 0.0

        val url = "http://$ipServidor/negocioxy/venta/editar_venta.php"
        val queue = Volley.newRequestQueue(this)
        val request = object : StringRequest(Method.POST, url,
            { response -> Toast.makeText(this, response, Toast.LENGTH_SHORT).show(); mostrarVentas() },
            { error -> Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show() }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return mutableMapOf(
                    "id" to id.toString(),
                    "cliente_nombre" to clienteNombre,
                    "producto_nombre" to productoNombre,
                    "producto_precio" to productoPrecio.toString(),
                    "cantidad" to cantidad.toString()
                )
            }
        }
        queue.add(request)
    }

    private fun mostrarVentas() {
        val url = "http://$ipServidor/negocioxy/venta/mostrar_ventas.php"
        val queue = Volley.newRequestQueue(this)
        val request = JsonArrayRequest(Request.Method.GET, url, null,
            { response ->
                ventasList.clear()
                val lista = mutableListOf<String>()
                for (i in 0 until response.length()) {
                    val venta = response.getJSONObject(i)
                    ventasList.add(venta)
                    lista.add(
                        "🆔 ID: ${venta.getInt("id")}\n" +
                                "👤 Cliente: ${venta.getString("cliente_nombre")}\n" +
                                "🛒 Producto: ${venta.getString("producto_nombre")}\n" +
                                "📦 Cantidad: ${venta.getInt("cantidad")}\n" +
                                "💰 Subtotal: Bs. ${venta.getInt("subtotal")}\n\n")
                }
                listViewVentas.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, lista)
            },
            { error -> Toast.makeText(this, "Error al mostrar ventas: ${error.message}", Toast.LENGTH_SHORT).show() }
        )
        queue.add(request)
    }
}
