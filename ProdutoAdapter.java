package com.example.estoqueatv.Validacao.View;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.estoqueatv.Model.Produto;
import com.example.estoqueatv.R;

import java.util.List;
import java.util.Locale;

public class ProdutoAdapter extends RecyclerView.Adapter<ProdutoAdapter.ProdutoViewHolder> {

    public interface OnProdutoActionListener {
        void onMovimentarClick(Produto produto);
        void onEditarClick(Produto produto);
        void onExcluirClick(Produto produto);
    }

    private List<Produto> listaProdutos;
    private final OnProdutoActionListener listener;

    public ProdutoAdapter(List<Produto> listaProdutos, OnProdutoActionListener listener) {
        this.listaProdutos = listaProdutos;
        this.listener = listener;
    }

    public void atualizarLista(List<Produto> novaLista) {
        this.listaProdutos = novaLista;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProdutoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_produto, parent, false);
        return new ProdutoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProdutoViewHolder holder, int position) {
        Produto p = listaProdutos.get(position);
        double subtotal = p.getQuantidadeProduto() * p.getValorProduto();

        holder.tvNome.setText(String.format(Locale.getDefault(),
                "ID #%d - %s", p.getIdProduto(), p.getNomeProduto()));
        holder.tvDetalhes.setText(String.format(Locale.getDefault(),
                "Qtd: %d | Unit.: R$ %.2f | Subtotal: R$ %.2f",
                p.getQuantidadeProduto(), p.getValorProduto(), subtotal));

        holder.btnMovimentar.setOnClickListener(v -> listener.onMovimentarClick(p));
        holder.btnEditar.setOnClickListener(v -> listener.onEditarClick(p));
        holder.btnExcluir.setOnClickListener(v -> listener.onExcluirClick(p));
    }

    @Override
    public int getItemCount() {
        return listaProdutos != null ? listaProdutos.size() : 0;
    }

    static class ProdutoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNome, tvDetalhes;
        Button btnMovimentar, btnEditar, btnExcluir;

        ProdutoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNome = itemView.findViewById(R.id.tvItemNome);
            tvDetalhes = itemView.findViewById(R.id.tvItemDetalhes);
            btnMovimentar = itemView.findViewById(R.id.btnItemMovimentar);
            btnEditar = itemView.findViewById(R.id.btnItemEditar);
            btnExcluir = itemView.findViewById(R.id.btnItemExcluir);
        }
    }
}