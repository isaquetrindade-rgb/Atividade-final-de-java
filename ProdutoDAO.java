package com.example.estoqueatv.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.estoqueatv.Model.Produto;

import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    private DbHelper dbHelper;

    public ProdutoDAO(Context context) {
        dbHelper = new DbHelper(context);
    }

    public long cadastrar(Produto produto) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("nomeProduto", produto.getNomeProduto());
        valores.put("quantidadeProduto", produto.getQuantidadeProduto());
        valores.put("valorProduto", produto.getValorProduto());

        long resultado = db.insert("produtos", null, valores);

        db.close();
        return resultado;
    }

    public List<Produto> listarTodos() {
        List<Produto> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor c = db.rawQuery("SELECT * FROM produtos", null);

        while (c.moveToNext()) {
                int id = c.getInt(0);
                String nome = c.getString(1);
                int qtd = c.getInt(2);
                double valor = c.getDouble(3);

            lista.add(new Produto(id, qtd, valor, nome));

        }

        c.close();
        db.close();
        return lista;

    }

public Produto buscarPorId(int idProduto) {
    SQLiteDatabase db = dbHelper.getReadableDatabase();
    Produto produto = null;

    Cursor c = db.rawQuery(
            "SELECT * FROM produtos WHERE idProduto = ?",
            new String[]{String.valueOf(idProduto)}
    );

    if (c.moveToFirst()) {
        int id = c.getInt(0);
        String nome = c.getString(1);
        int qtd = c.getInt(2);
        double valor = c.getDouble(3);

        produto = new Produto(id, qtd, valor, nome);
    }

    c.close();
    db.close();
    return produto;
}

    public int editar(Produto p) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues valores = new ContentValues();

        valores.put("nomeProduto", p.getNomeProduto());
        valores.put("quantidadeProduto", p.getQuantidadeProduto());
        valores.put("valorProduto", p.getValorProduto());

        int linhasAfetadas = db.update(
                "produtos",
                valores,
                "idProduto = ?",
                new String[]{String.valueOf(p.getIdProduto())}
        );

        db.close();
        return linhasAfetadas;
    }

    public int excluir(int idProduto) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        int linhasAfetadas = db.delete(
                "produtos",
                "idProduto = ?",
                new String[]{String.valueOf(idProduto)}
        );

        db.close();
        return linhasAfetadas;
    }
}