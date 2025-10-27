package com.example.practica_mysql

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val ipServidor = findViewById<EditText>(R.id.ipServidor)
        val usuario = findViewById<EditText>(R.id.usuario)
        val contrasena = findViewById<EditText>(R.id.contrasena)
        val ingresar = findViewById<Button>(R.id.ingresar)
        val registrarse = findViewById<Button>(R.id.registrarse) 

        val queue = Volley.newRequestQueue(this)

        // LOGIN
        ingresar.setOnClickListener {
            val ip = ipServidor.text.toString().trim()
            val user = usuario.text.toString().trim()
            val pass = contrasena.text.toString().trim()

            if (ip.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val url = "http://$ip/negocioxy/login.php"

            val stringRequest = object : StringRequest(
                Request.Method.POST, url,
                { response ->
                    if (response.trim() == "success") {
                        val intent = Intent(this, MenuActivity::class.java)
                        intent.putExtra("ip_servidor", ip)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                    }
                },
                { error ->
                    Toast.makeText(this, "Error de conexión: ${error.message}", Toast.LENGTH_LONG).show()
                }
            ) {
                override fun getParams(): MutableMap<String, String> {
                    val params = HashMap<String, String>()
                    params["usuario"] = user
                    params["contrasena"] = pass
                    return params
                }
            }
            queue.add(stringRequest)
        }

        // REGISTRARSE
        registrarse.setOnClickListener {
            val ip = ipServidor.text.toString().trim()
            val user = usuario.text.toString().trim()
            val pass = contrasena.text.toString().trim()

            if (ip.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val url = "http://$ip/negocioxy/registrar_usuario.php"

            val stringRequest = object : StringRequest(
                Request.Method.POST, url,
                { response ->
                    if (response.trim() == "success") {
                        Toast.makeText(this, "Usuario registrado correctamente", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Error al registrar usuario: $response", Toast.LENGTH_SHORT).show()
                    }
                },
                { error ->
                    Toast.makeText(this, "Error de conexión: ${error.message}", Toast.LENGTH_LONG).show()
                }
            ) {
                override fun getParams(): MutableMap<String, String> {
                    val params = HashMap<String, String>()
                    params["usuario"] = user
                    params["contrasena"] = pass
                    return params
                }
            }
            queue.add(stringRequest)
        }
    }
}
