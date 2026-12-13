package com.example.estoqueatv.DAO;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

 public class DbHelper extends SQLiteOpenHelper {

        public DbHelper(Context context) {
            super(context, "estoque.db", null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE produtos ("
                    + "idProduto INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "nomeProduto TEXT NOT NULL,"
                    + "quantidadeProduto INT NOT NULL,"
                    + "valorProduto DECIMAL(10,2) NOT NULL)");
        }

    @Override
    public void onUpgrade(SQLiteDatabase db, int antiga, int nova) {
        db.execSQL("DROP TABLE IF EXISTS estoque");
        onCreate(db);

    }
}
