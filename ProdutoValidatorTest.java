package com.example.estoqueatv;

import com.example.estoqueatv.Model.Produto;
import com.example.estoqueatv.Validacao.View.DadosInvalidosException;
import com.example.estoqueatv.Validacao.View.ProdutoValidator;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ProdutoValidatorTest {

    private ProdutoValidator validator;

    @Before
    public void setUp() {
        validator = new ProdutoValidator();
    }

    // Teste 1: Relacionado ao RF01 (Cadastro com nome vazio deve lançar exceção)
    @Test(expected = DadosInvalidosException.class)
    public void deveLancarExcecaoQuandoNomeForVazio() throws DadosInvalidosException {
        Produto produtoInvalido = new Produto("", 10, 50.0);
        validator.validarProduto(produtoInvalido);
    }

    // Teste 2: Relacionado ao RF05 (Entrada de estoque deve somar corretamente)
    @Test
    public void deveSomarQuantidadeCorretamenteNaEntrada() throws DadosInvalidosException {
        int novaQuantidade = validator.calcularEntrada(10, 5);
        assertEquals(15, novaQuantidade);
    }

    // Teste 3: Relacionado ao RF06 (Saída maior que o estoque disponível deve lançar exceção)
    @Test(expected = DadosInvalidosException.class)
    public void deveLancarExcecaoQuandoSaidaForMaiorQueEstoque() throws DadosInvalidosException {
        validator.calcularSaida(10, 15);
    }
}