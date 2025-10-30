package br.com.portoresolve.geradorpdf.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Orcamento {

    // Dados do orçamento
    private String numeroOrdemServico;
    private String nomeClienteProprietario;
    private String placa;
    private String marcaModelo;
    private String ano;
    private LocalDate dataExpiracao;
    private LocalDate dataVistoria;

    // Descrição do reparo
    private String descricaoReparo;

    // Peças
    private List<Peca> pecas;

    // Mão de obra
    private List<MaoObra> maosDeObra;

    // Fotos
    private List<String> fotosAreaImpactada;  // URLs ou paths
    private List<FotoVeiculo> frenteFotos;
    private List<FotoVeiculo> lateralDireitaFotos;
    private List<FotoVeiculo> traseiraFotos;
    private List<FotoVeiculo> lateralEsquerdaFotos;

    // Valores
    private BigDecimal subtotal;
    private BigDecimal valorAtualizado;
    private BigDecimal valorEntrada;
    private BigDecimal entrada;

    /**
     * Classe interna para representar uma peça
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Peca {
        private String nome;
        private String lado;  // "esquerdo", "direito", etc
        private TipoServico tipo;  // FUNILARIA, PINTURA
        private BigDecimal preco;

        public enum TipoServico {
            FUNILARIA, PINTURA
        }
    }

    /**
     * Classe interna para representar mão de obra
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MaoObra {
        private String descricao;
        private String classificacao;  // "lustrada", "lavada", etc
        private BigDecimal preco;
    }

    /**
     * Classe interna para representar foto do veículo
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FotoVeiculo {
        private String caminhoArquivo;
        private int sequencia;
    }
}