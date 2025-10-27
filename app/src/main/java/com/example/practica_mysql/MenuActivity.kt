package com.example.practica_mysql

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        // Referenciar los botones del XML
        val btnCliente = findViewById<Button>(R.id.cliente)
        val btnProducto = findViewById<Button>(R.id.producto)
        val btnCategoria = findViewById<Button>(R.id.categoria)
        val btnProveedor = findViewById<Button>(R.id.proveedor)
        val btnVenta = findViewById<Button>(R.id.venta)

        // Obtener IP del MainActivity (si existe)
        val ip = intent.getStringExtra("ip_servidor")

        // ---------- Acciones de los botones ----------
        btnCliente.setOnClickListener {
            val intent = Intent(this, ClienteActivity::class.java)
            intent.putExtra("ip_servidor", ip)
            startActivity(intent)
        }

        btnProducto.setOnClickListener {
            val intent = Intent(this, ProductoActivity::class.java)
            intent.putExtra("ip_servidor", ip)
            startActivity(intent)
        }

        btnCategoria.setOnClickListener {
            val intent = Intent(this, CategoriaActivity::class.java)
            intent.putExtra("ip_servidor", ip)
            startActivity(intent)
        }

        btnProveedor.setOnClickListener {
            val intent = Intent(this, ProveedorActivity::class.java)
            intent.putExtra("ip_servidor", ip)
            startActivity(intent)
        }

        btnVenta.setOnClickListener {
            val intent = Intent(this, VentaActivity::class.java)
            intent.putExtra("ip_servidor", ip)
            startActivity(intent)
        }
    }
}
