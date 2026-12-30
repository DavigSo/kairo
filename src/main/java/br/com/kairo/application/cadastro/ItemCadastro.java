package br.com.kairo.application.cadastro;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Itens que o usuário cadastra num espaço; valores simples, validados ao virar objeto de domínio.
 */
public sealed interface ItemCadastro {

  String id();

  String titular();

  String nome();

  String tipo();

  ItemCadastro comId(String novoId);

  record Pagamento(int dia, BigDecimal valor) {}

  /** {@code ate} nulo: sem data de término. Competências no formato {@code aaaa-mm}. */
  record ReceitaCad(
      String id,
      String titular,
      String nome,
      String tipoReceita,
      String desde,
      String ate,
      List<Pagamento> pagamentos)
      implements ItemCadastro {

    @Override
    public String tipo() {
      return "receita";
    }

    @Override
    public ItemCadastro comId(String novoId) {
      return new ReceitaCad(novoId, titular, nome, tipoReceita, desde, ate, pagamentos);
    }
  }

  /** Variável: o valor é uma estimativa. */
  record DespesaCad(
      String id,
      String titular,
      String nome,
      int dia,
      BigDecimal valor,
      boolean variavel,
      String desde)
      implements ItemCadastro {

    @Override
    public String tipo() {
      return "despesa";
    }

    @Override
    public ItemCadastro comId(String novoId) {
      return new DespesaCad(novoId, titular, nome, dia, valor, variavel, desde);
    }
  }

  record Compra(String id, String descricao, BigDecimal total, int parcelas, LocalDate data) {}

  record CartaoCad(
      String id, String titular, String nome, int fechamento, int vencimento, List<Compra> compras)
      implements ItemCadastro {

    @Override
    public String tipo() {
      return "cartao";
    }

    @Override
    public ItemCadastro comId(String novoId) {
      return new CartaoCad(novoId, titular, nome, fechamento, vencimento, compras);
    }
  }

  /** {@code nome} é o credor; {@code proximaParcelaEm} é a primeira parcela ainda em aberto. */
  record AcordoCad(
      String id,
      String titular,
      String nome,
      BigDecimal valorParcela,
      int totalParcelas,
      int parcelasPagas,
      String proximaParcelaEm,
      int dia)
      implements ItemCadastro {

    @Override
    public String tipo() {
      return "acordo";
    }

    @Override
    public ItemCadastro comId(String novoId) {
      return new AcordoCad(
          novoId, titular, nome, valorParcela, totalParcelas, parcelasPagas, proximaParcelaEm, dia);
    }
  }

  /**
   * {@code nome} é o credor. Sem {@code parcela} a dívida está sem plano de pagamento: conta no
   * saldo devedor, mas não entra na projeção. Taxa nula equivale a sem juros.
   */
  record DividaCad(
      String id,
      String titular,
      String nome,
      BigDecimal saldo,
      BigDecimal taxaMensal,
      BigDecimal parcela,
      String proximaParcelaEm,
      Integer vencimento)
      implements ItemCadastro {

    @Override
    public String tipo() {
      return "divida";
    }

    public boolean semPlano() {
      return parcela == null || parcela.signum() == 0;
    }

    @Override
    public ItemCadastro comId(String novoId) {
      return new DividaCad(
          novoId, titular, nome, saldo, taxaMensal, parcela, proximaParcelaEm, vencimento);
    }
  }
}
