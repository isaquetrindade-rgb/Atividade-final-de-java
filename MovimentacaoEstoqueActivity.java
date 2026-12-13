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

import java.util.Locale;

public class MovimentacaoEstoqueActivity extends AppCompatActivity {

    private TextView tvInfoProduto;
    private EditText etQtdMovimentacao;

    private ProdutoDAO produtoDAO;
    private ProdutoValidator validator;
    private Produto produtoAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movimentacao_estoque);

        produtoDAO = new ProdutoDAO(this);
        validator = new ProdutoValidator();

        tvInfoProduto = findViewById(R.id.tvInfoProduto);
        etQtdMovimentacao = findViewById(R.id.etQtdMovimentacao);
        Button btnEntrada = findViewById(R.id.btnConfirmarEntrada);
        Button btnSaida = findViewById(R.id.btnConfirmarSaida);
        Button btnVoltar = findViewById(R.id.btnVoltarMovimentacao);

        int idProduto = getIntent().getIntExtra("idProduto", -1);
        carregarProduto(idProduto);

        btnEntrada.setOnClickListener(v -> processarMovimentacao(true));
        btnSaida.setOnClickListener(v -> processarMovimentacao(false));
        btnVoltar.setOnClickListener(v -> finish());
    }

    private void carregarProduto(int id) {
        try {
            produtoAtual = produtoDAO.buscarPorId(id);
            if (produtoAtual != null) {
                tvInfoProduto.setText(String.format(Locale.getDefault(),
                        "Produto: %s (ID: %d)\nEstoque atual: %d un. | Valor unit.: R$ %.2f",
                        produtoAtual.getNomeProduto(),
                        produtoAtual.getIdProduto(),
                        produtoAtual.getQuantidadeProduto(),
                        produtoAtual.getValorProduto()));
            } else {
                Toast.makeText(this, "Produto não encontrado.", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (Exception e) {
            Log.e("MovimentacaoEstoque", "Erro ao carregar produto", e);
            Toast.makeText(this, "Erro ao consultar o banco.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void processarMovimentacao(boolean isEntrada) {
        if (produtoAtual == null) return;

        String textoQtd = etQtdMovimentacao.getText().toString().trim();
        if (textoQtd.isEmpty()) {
            Toast.makeText(this, "Informe a quantidade.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int qtd = Integer.parseInt(textoQtd);
            int novaQuantidade = isEntrada
                    ? validator.calcularEntrada(produtoAtual.getQuantidadeProduto(), qtd)
                    : validator.calcularSaida(produtoAtual.getQuantidadeProduto(), qtd);

            produtoAtual.setQuantidadeProduto(novaQuantidade);
            produtoDAO.editar(produtoAtual);

            Toast.makeText(this,
                    isEntrada ? "Entrada registrada com sucesso!" : "Saída registrada com sucesso!",
                    Toast.LENGTH_SHORT).show();
            finish();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Digite um número inteiro válido.", Toast.LENGTH_SHORT).show();
        } catch (DadosInvalidosException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("MovimentacaoEstoque", "Erro ao atualizar estoque", e);
            Toast.makeText(this, "Erro ao salvar no banco.", Toast.LENGTH_SHORT).show();
        }
    }
}