package com.example.estoqueatv.Validacao.View;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.estoqueatv.DAO.ProdutoDAO;
import com.example.estoqueatv.Model.Produto;
import com.example.estoqueatv.R;

public class CadastroProdutoActivity extends AppCompatActivity {

    private EditText etNome, etQuantidade, etValor;
    private TextView tvTitulo;

    private ProdutoDAO produtoDAO;
    private ProdutoValidator validator;
    private int idProdutoEdicao = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_produto);

        produtoDAO = new ProdutoDAO(this);
        validator = new ProdutoValidator();

        tvTitulo = findViewById(R.id.tvTituloCadastro);
        etNome = findViewById(R.id.etNomeProduto);
        etQuantidade = findViewById(R.id.etQuantidadeProduto);
        etValor = findViewById(R.id.etValorProduto);
        Button btnSalvar = findViewById(R.id.btnSalvarProduto);
        Button btnCancelar = findViewById(R.id.btnCancelarCadastro);

        if (getIntent().hasExtra("idProduto")) {
            idProdutoEdicao = getIntent().getIntExtra("idProduto", -1);
            carregarDadosParaEdicao(idProdutoEdicao);
        }

        btnSalvar.setOnClickListener(v -> salvarProduto());
        btnCancelar.setOnClickListener(v -> finish());
    }

    private void carregarDadosParaEdicao(int id) {
        try {
            Produto produto = produtoDAO.buscarPorId(id);
            if (produto != null) {
                tvTitulo.setText("Editar Produto");
                etNome.setText(produto.getNomeProduto());
                etQuantidade.setText(String.valueOf(produto.getQuantidadeProduto()));
                etValor.setText(String.valueOf(produto.getValorProduto()));
            }
        } catch (Exception e) {
            Log.e("CadastroProduto", "Erro ao carregar produto para edição", e);
            Toast.makeText(this, "Erro ao carregar dados.", Toast.LENGTH_SHORT).show();
        }
    }

    private void salvarProduto() {
        try {
            String nome = etNome.getText().toString().trim();
            String qtdTexto = etQuantidade.getText().toString().trim();
            String valorTexto = etValor.getText().toString().trim();

            if (qtdTexto.isEmpty() || valorTexto.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos.", Toast.LENGTH_SHORT).show();
                return;
            }

            int quantidade = Integer.parseInt(qtdTexto);
            double valor = Double.parseDouble(valorTexto);

            Produto produto = (idProdutoEdicao == -1)
                    ? new Produto(nome, quantidade, valor)
                    : new Produto(idProdutoEdicao, quantidade, valor, nome);

            validator.validarProduto(produto);

            if (idProdutoEdicao == -1) {
                long res = produtoDAO.cadastrar(produto);
                if (res != -1) {
                    Toast.makeText(this, "Produto cadastrado!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Erro ao cadastrar no banco.", Toast.LENGTH_SHORT).show();
                }
            } else {
                int linhas = produtoDAO.editar(produto);
                if (linhas > 0) {
                    Toast.makeText(this, "Produto atualizado!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Erro ao atualizar no banco.", Toast.LENGTH_SHORT).show();
                }
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Quantidade ou valor inválido.", Toast.LENGTH_SHORT).show();
        } catch (DadosInvalidosException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("CadastroProduto", "Erro ao salvar produto", e);
            Toast.makeText(this, "Erro inesperado ao salvar.", Toast.LENGTH_SHORT).show();
        }
    }
}