package com.example.estoqueatv.Validacao.View;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.estoqueatv.DAO.ProdutoDAO;
import com.example.estoqueatv.Model.Produto;
import com.example.estoqueatv.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etBuscarId;
    private TextView tvResumoEstoque;

    private ProdutoDAO produtoDAO;
    private ProdutoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        produtoDAO = new ProdutoDAO(this);

        etBuscarId = findViewById(R.id.etBuscarId);
        Button btnBuscarId = findViewById(R.id.btnBuscarId);
        Button btnVisualizarTodos = findViewById(R.id.btnVisualizarTodos);
        RecyclerView recyclerProdutos = findViewById(R.id.recyclerProdutos);
        tvResumoEstoque = findViewById(R.id.tvResumoEstoque);
        Button btnCadastrarProduto = findViewById(R.id.btnCadastrarProduto);

        recyclerProdutos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProdutoAdapter(new ArrayList<>(), new ProdutoAdapter.OnProdutoActionListener() {
            @Override
            public void onMovimentarClick(Produto produto) {
                // Abre a Tela 3 (MovimentacaoEstoqueActivity)
                Intent intent = new Intent(MainActivity.this, MovimentacaoEstoqueActivity.class);
                intent.putExtra("idProduto", produto.getIdProduto());
                startActivity(intent);
            }


            @Override
            public void onEditarClick(Produto produto) {
                // Abre a Tela 2 (CadastroProdutoActivity) em modo edição
                Intent intent = new Intent(MainActivity.this, CadastroProdutoActivity.class);
                intent.putExtra("idProduto", produto.getIdProduto());
                startActivity(intent);
            }

            @Override
            public void onExcluirClick(Produto produto) {
                confirmarExclusao(produto);
            }
        });
        recyclerProdutos.setAdapter(adapter);

        btnBuscarId.setOnClickListener(v -> buscarPorId());

        btnVisualizarTodos.setOnClickListener(v -> {
            etBuscarId.setText("");
            carregarProdutos();
        });

        // Abre a Tela 2 (CadastroProdutoActivity) em modo novo cadastro
        btnCadastrarProduto.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CadastroProdutoActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarProdutos();
    }

    private void carregarProdutos() {
        try {
            List<Produto> lista = produtoDAO.listarTodos();
            adapter.atualizarLista(lista);
            atualizarResumo(lista);
        } catch (Exception e) {
            Log.e("MainActivity", "Erro ao listar produtos", e);
            Toast.makeText(this, "Erro ao carregar produtos.", Toast.LENGTH_SHORT).show();
        }
    }

    private void buscarPorId() {
        String textoId = etBuscarId.getText().toString().trim();
        if (textoId.isEmpty()) {
            Toast.makeText(this, "Digite um ID para buscar.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int id = Integer.parseInt(textoId);
            Produto encontrado = produtoDAO.buscarPorId(id);
            List<Produto> resultado = new ArrayList<>();
            if (encontrado != null) {
                resultado.add(encontrado);
            } else {
                Toast.makeText(this, "Produto não encontrado.", Toast.LENGTH_SHORT).show();
            }
            adapter.atualizarLista(resultado);
            atualizarResumo(resultado);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "O ID deve ser um número inteiro.", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("MainActivity", "Erro ao buscar por ID", e);
            Toast.makeText(this, "Erro ao consultar o banco.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmarExclusao(Produto produto) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar Exclusão Permanente")
                .setMessage("Deseja excluir permanentemente o produto \"" + produto.getNomeProduto() + "\"?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    try {
                        produtoDAO.excluir(produto.getIdProduto());
                        carregarProdutos();
                        Toast.makeText(this, "Produto excluído.", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Log.e("MainActivity", "Erro ao excluir produto", e);
                        Toast.makeText(this, "Erro ao excluir do banco.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void atualizarResumo(List<Produto> lista) {
        int totalItens = 0;
        double valorTotal = 0.0;
        for (Produto p : lista) {
            totalItens += p.getQuantidadeProduto();
            valorTotal += (p.getQuantidadeProduto() * p.getValorProduto());
        }
        tvResumoEstoque.setText(String.format(Locale.getDefault(),
                "Total em estoque: %d un. | Valor total: R$ %.2f", totalItens, valorTotal));
    }
}