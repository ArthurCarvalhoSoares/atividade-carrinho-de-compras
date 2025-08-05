package com.example.carrinhodecompras

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale


class MainActivity : AppCompatActivity() {
    private val listaProdutos = mutableListOf<produto>()
    private lateinit var adapter: ArrayAdapter<produto>

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Referências aos elementos da tela
        val nomeproduto = findViewById<EditText>(R.id.editTextnome)
        val precoproduto = findViewById<EditText>(R.id.editTextpreco)
        val precototal = findViewById<TextView>(R.id.textViewtotal)
        val listaproduto = findViewById<ListView>(R.id.listView2)
        val botaoconfirmar = findViewById<Button>(R.id.button)

        // Formatador para moeda brasileira
        val formatador = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale("pt", "BR")))

        // Adapter com formatação
        adapter = object : ArrayAdapter<produto>(this, android.R.layout.simple_list_item_1, listaProdutos) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                val produto = getItem(position)
                val precoFormatado = formatador.format(produto?.preco ?: 0.0)
                view.text = "${produto?.nome} - R$ $precoFormatado"
                return view
            }
        }

        listaproduto.adapter = adapter

        // Lógica do botão de adicionar
        botaoconfirmar.setOnClickListener {
            val nome = nomeproduto.text.toString().trim()
            val precoTexto = precoproduto.text.toString().replace(",", ".").trim()
            val preco = precoTexto.toDoubleOrNull()

            if (nome.isNotEmpty() && preco != null) {
                val produto = produto(nome, preco)
                listaProdutos.add(produto)
                adapter.notifyDataSetChanged()

                val total = listaProdutos.sumOf { it.preco }
                precototal.text = "Total: R$ ${formatador.format(total)}"

                nomeproduto.text.clear()
                precoproduto.text.clear()
            } else {
                Toast.makeText(this, "Preencha corretamente nome e preço", Toast.LENGTH_SHORT).show()
            }
        }

        // Editar produto ao clicar
        listaproduto.setOnItemClickListener { _, _, position, _ ->
            val item = listaProdutos[position]

            val layout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(50, 40, 50, 10)
            }

            val inputNome = EditText(this).apply {
                setText(item.nome)
                hint = "Nome do produto"
            }

            val inputPreco = EditText(this).apply {
                setText(item.preco.toString().replace(".", ","))
                inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
                hint = "Preço"
            }

            layout.addView(inputNome)
            layout.addView(inputPreco)

            AlertDialog.Builder(this)
                .setTitle("Editar produto")
                .setView(layout)
                .setPositiveButton("Salvar") { _, _ ->
                    val nomeEditado = inputNome.text.toString().trim()
                    val precoEditado = inputPreco.text.toString().replace(",", ".").toDoubleOrNull()

                    if (nomeEditado.isNotEmpty() && precoEditado != null) {
                        listaProdutos[position] = produto(nomeEditado, precoEditado)
                        adapter.notifyDataSetChanged()
                        val total = listaProdutos.sumOf { it.preco }
                        precototal.text = "Total: R$ ${formatador.format(total)}"
                    } else {
                        Toast.makeText(this, "Dados inválidos", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

// Excluir produto ao pressionar e segurar
        listaproduto.setOnItemLongClickListener { _, _, position, _ ->
            AlertDialog.Builder(this)
                .setTitle("Excluir")
                .setMessage("Deseja excluir este item?")
                .setPositiveButton("Sim") { _, _ ->
                    listaProdutos.removeAt(position)
                    adapter.notifyDataSetChanged()
                    val total = listaProdutos.sumOf { it.preco }
                    precototal.text = "Total: R$ ${formatador.format(total)}"
                }
                .setNegativeButton("Cancelar", null)
                .show()
            true
        }
    }
}
