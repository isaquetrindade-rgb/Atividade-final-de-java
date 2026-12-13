package com.example.estoqueatv.Validacao.View;

import com.example.estoqueatv.Model.Produto;

/**
 * Classe responsavel por validar os dados e movimentacoes de estoque de um produto.
 */
public class ProdutoValidator {

    /**
     * Valida os dados basicos de um produto antes de cadastrar ou editar.
     *
     * @param produto Produto a ser validado.
     * @throws DadosInvalidosException Caso o nome seja vazio, quantidade negativa ou valor menor ou igual a zero.
     */
    public void validarProduto(Produto produto) throws DadosInvalidosException {
        if (produto == null) {
            throw new DadosInvalidosException("O produto não pode ser nulo.");
        }
        if (produto.getNomeProduto() == null || produto.getNomeProduto().trim().isEmpty()) {
            throw new DadosInvalidosException("O nome do produto é obrigatório.");
        }
        if (produto.getQuantidadeProduto() < 0) {
            throw new DadosInvalidosException("A quantidade não pode ser negativa.");
        }
        if (produto.getValorProduto() <= 0) {
            throw new DadosInvalidosException("O valor do produto deve ser maior que zero.");
        }
    }

    /**
     * Calcula a nova quantidade apos uma entrada de estoque .
     *
     * @param quantidadeAtual Quantidade atual em estoque.
     * @param quantidadeEntrada Quantidade que esta entrando.
     * @return Nova quantidade total.
     * @throws DadosInvalidosException Caso a quantidade de entrada seja menor ou igual a zero.
     */
    public int calcularEntrada(int quantidadeAtual, int quantidadeEntrada) throws DadosInvalidosException {
        if (quantidadeEntrada <= 0) {
            throw new DadosInvalidosException("A quantidade de entrada deve ser maior que zero.");
        }
        return quantidadeAtual + quantidadeEntrada;
    }

    /**
     * Calcula a nova quantidade apas uma saida de estoque.
     *
     * @param quantidadeAtual Quantidade atual em estoque.
     * @param quantidadeSaida Quantidade que esta saindo.
     * @return Nova quantidade restante.
     * @throws DadosInvalidosException Caso a saida seja invalida ou maior que o estoque disponivel.
     */
    public int calcularSaida(int quantidadeAtual, int quantidadeSaida) throws DadosInvalidosException {
        if (quantidadeSaida <= 0) {
            throw new DadosInvalidosException("A quantidade de saída deve ser maior que zero.");
        }
        if (quantidadeSaida > quantidadeAtual) {
            throw new DadosInvalidosException("Estoque insuficiente para realizar essa saída.");
        }
        return quantidadeAtual - quantidadeSaida;
    }
}