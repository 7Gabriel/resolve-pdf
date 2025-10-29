package br.com.portoresolve.geradorpdf.service;

import br.com.portoresolve.geradorpdf.model.Orcamento;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.BorderRadius;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Slf4j
@Service
public class PdfGeneratorService {

    private static final Color AZUL_ESCURO = new DeviceRgb(0, 31, 128);
    private static final Color CINZA_FUNDO = new DeviceRgb(245, 246, 248);
    private static final Color VERDE_TAG = new DeviceRgb(144, 238, 144);
    private static final Color AZUL_TAG = new DeviceRgb(173, 216, 230);
    private static final Color AMARELO_TAG = new DeviceRgb(255, 250, 205);
    private static final Color AZUL_LINK = new DeviceRgb(41, 128, 185);
    private static final Color TEXTO_CINZA = new DeviceRgb(100, 100, 100);
    private static final Color BRANCO = new DeviceRgb(255, 255, 255);

    private static final float BORDER_RADIUS = 8f;
    private static final float BORDER_RADIUS_SMALL = 5f;

    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ByteArrayOutputStream gerarPdfOrcamento(Orcamento orcamento) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf, PageSize.A4);

        document.setMargins(0, 0, 0, 0);

        try {
            // Cabeçalho azul com bordas arredondadas
            adicionarCabecalho(document);

            // Container principal
            Div container = new Div()
                    .setPadding(20)
                    .setBackgroundColor(BRANCO);

            // Layout em duas colunas
            Table mainLayout = new Table(new float[]{1, 1})
                    .useAllAvailableWidth()
                    .setBorder(Border.NO_BORDER);

            // COLUNA ESQUERDA
            Cell colunaEsquerda = new Cell()
                    .setBorder(Border.NO_BORDER)
                    .setPaddingRight(15);

            adicionarDetalhesOrcamento(colunaEsquerda, orcamento);
            adicionarDadosOrcamentoEsquerda(colunaEsquerda, orcamento);
            adicionarDescricaoReparo(colunaEsquerda, orcamento);
            adicionarTabelaPecas(colunaEsquerda, orcamento);
            adicionarTabelaMaoObra(colunaEsquerda, orcamento);

            mainLayout.addCell(colunaEsquerda);

            // COLUNA DIREITA
            Cell colunaDireita = new Cell()
                    .setBorder(Border.NO_BORDER)
                    .setPaddingLeft(15);

            adicionarDadosOrcamentoDireita(colunaDireita, orcamento);

            mainLayout.addCell(colunaDireita);

            container.add(mainLayout);
            document.add(container);

            // RODAPÉ SEPARADO com margem
            adicionarRodapeSeparado(document);

        } finally {
            document.close();
        }

        return baos;
    }

    private void adicionarCabecalho(Document document) {
        // Container com margem para criar bordas arredondadas
        Div cabecalhoContainer = new Div()
                .setMargin(15)
                .setMarginBottom(0);

        Div cabecalho = new Div()
                .setBackgroundColor(AZUL_ESCURO)
                .setPadding(30)
                .setHeight(120)
                .setBorderRadius(new BorderRadius(BORDER_RADIUS)); // Arredondado em cima

        Table headerTable = new Table(new float[]{2, 3})
                .useAllAvailableWidth()
                .setBorder(Border.NO_BORDER);

        Cell logoCell = new Cell()
                .setBorder(Border.NO_BORDER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);

        Paragraph logoText = new Paragraph("Porto Serviço")
                .setFontColor(BRANCO)
                .setFontSize(26)
                .setBold()
                .setMargin(0);

        Paragraph slogan = new Paragraph("Tudo evolui, o jeito de reparar\no seu carro também.")
                .setFontColor(BRANCO)
                .setFontSize(13)
                .setMarginTop(8);

        logoCell.add(logoText);
        logoCell.add(slogan);

        Cell imagemCell = new Cell()
                .setBorder(Border.NO_BORDER)
                .setTextAlignment(TextAlignment.RIGHT)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);

        try {
            InputStream imageStream = getClass().getResourceAsStream("/static/images/foto-porto.png");

            if (imageStream != null) {
                ImageData imageData = ImageDataFactory.create(imageStream.readAllBytes());
                Image carImage = new Image(imageData)
                        .setWidth(250)
                        .setAutoScale(true);
                imagemCell.add(carImage);
                log.info("Imagem do cabeçalho carregada com sucesso");
            } else {
                try {
                    ImageData imageData = ImageDataFactory.create("src/main/resources/static/images/foto-porto.png");
                    Image carImage = new Image(imageData)
                            .setWidth(250)
                            .setAutoScale(true);
                    imagemCell.add(carImage);
                    log.info("Imagem do cabeçalho carregada do filesystem");
                } catch (Exception e) {
                    log.warn("Imagem não encontrada: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Erro ao carregar imagem: {}", e.getMessage());
        }

        headerTable.addCell(logoCell);
        headerTable.addCell(imagemCell);

        cabecalho.add(headerTable);
        cabecalhoContainer.add(cabecalho);
        document.add(cabecalhoContainer);
    }

    private void adicionarDetalhesOrcamento(Cell cell, Orcamento orcamento) {
        Paragraph titulo = new Paragraph("DETALHES DO ORÇAMENTO")
                .setFontSize(9)
                .setBold()
                .setFontColor(TEXTO_CINZA)
                .setMarginTop(0)
                .setMarginBottom(12);
        cell.add(titulo);

        // Orçamento com número real
        String numeroOS = orcamento.getNumeroOrdemServico() != null ?
                orcamento.getNumeroOrdemServico() : "[não informado]";

        Paragraph orcamentoNum = new Paragraph()
                .setFontSize(9)
                .add("📋 Orçamento ").setFontColor(AZUL_ESCURO)
                .add(new Text(numeroOS))
                .setMarginBottom(5);
        cell.add(orcamentoNum);

        Paragraph pontoOficina = new Paragraph()
                .setFontSize(9)
                .setFontColor(TEXTO_CINZA)
                .add("📍 [ponto-oficina]\n   [address]")
                .setMarginBottom(15);
        cell.add(pontoOficina);
    }

    private void adicionarDadosOrcamentoEsquerda(Cell cell, Orcamento orcamento) {
        Paragraph titulo = new Paragraph("Dados do orçamento")
                .setFontSize(10)
                .setBold()
                .setMarginBottom(8);
        cell.add(titulo);

        // Dados reais do orçamento
        String numeroOS = orcamento.getNumeroOrdemServico() != null ?
                orcamento.getNumeroOrdemServico() : "[não informado]";
        String nomeCliente = orcamento.getNomeClienteProprietario() != null ?
                orcamento.getNomeClienteProprietario() : "[não informado]";
        String placa = orcamento.getPlaca() != null ?
                orcamento.getPlaca() : "[não informada]";
        String marcaModelo = orcamento.getMarcaModelo() != null ?
                orcamento.getMarcaModelo() : "[não informado]";
        String ano = orcamento.getAno() != null ?
                orcamento.getAno() : "[não informado]";

        Paragraph dados = new Paragraph()
                .setFontSize(9)
                .setFontColor(TEXTO_CINZA)
                .add("Número da ordem de serviço: " + numeroOS + "\n")
                .add("Nome do solicitante: " + nomeCliente + "\n")
                .add("Informações do veículo:\n")
                .add("  (placa): " + placa + "\n")
                .add("  (marca modelo): " + marcaModelo + "\n")
                .add("  (ano): " + ano + "\n")
                .setMarginBottom(10);
        cell.add(dados);

        // Data de expiração real
        String dataExpiracao = "[não informada]";
        if (orcamento.getDataExpiracao() != null) {
            dataExpiracao = orcamento.getDataExpiracao().format(DATE_FORMAT);
        }

        Paragraph dataExp = new Paragraph()
                .setFontSize(9)
                .add("Data da expiração: ").setFontColor(AZUL_ESCURO)
                .add(new Text(dataExpiracao))
                .setMarginBottom(15);
        cell.add(dataExp);
    }

    private void adicionarDescricaoReparo(Cell cell, Orcamento orcamento) {
        Paragraph titulo = new Paragraph("Descrição de reparo:")
                .setFontSize(10)
                .setBold()
                .setMarginBottom(5);
        cell.add(titulo);

        Paragraph descricaoLabel = new Paragraph("Descrição detalhada da área que precisa ser reparada")
                .setFontSize(8)
                .setFontColor(TEXTO_CINZA)
                .setMarginBottom(5);
        cell.add(descricaoLabel);

        Div descricaoBox = new Div()
                .setBackgroundColor(CINZA_FUNDO)
                .setPadding(10)
                .setMinHeight(60)
                .setMarginBottom(15)
                .setBorderRadius(new BorderRadius(BORDER_RADIUS_SMALL));

        // Descrição real
        String descricaoTexto = orcamento.getDescricaoReparo() != null &&
                !orcamento.getDescricaoReparo().trim().isEmpty() ?
                orcamento.getDescricaoReparo() :
                "Aguardando descrição detalhada do reparo.";

        Paragraph descricao = new Paragraph(descricaoTexto).setFontSize(9);
        descricaoBox.add(descricao);
        cell.add(descricaoBox);
    }

    private void adicionarTabelaPecas(Cell cell, Orcamento orcamento) {
        Paragraph titulo = new Paragraph("Peças")
                .setFontSize(10)
                .setBold()
                .setMarginBottom(10);
        cell.add(titulo);

        if (orcamento.getPecas() != null && !orcamento.getPecas().isEmpty()) {
            for (Orcamento.Peca peca : orcamento.getPecas()) {
                Table pecaRow = new Table(new float[]{2, 1.2f, 1.2f, 1})
                        .useAllAvailableWidth()
                        .setBorder(Border.NO_BORDER)
                        .setMarginBottom(8);

                // Nome real da peça
                String nomePeca = peca.getNome() != null ? peca.getNome() : "[não informado]";
                Cell nomePecaCell = new Cell()
                        .add(new Paragraph(nomePeca).setFontSize(9))
                        .setBorder(Border.NO_BORDER)
                        .setPadding(0);
                pecaRow.addCell(nomePecaCell);

                // Tag funilaria/pintura baseada no tipo real
                Cell tagTipoCell = new Cell()
                        .setBorder(Border.NO_BORDER)
                        .setPadding(0);

                String tipoTexto = peca.getTipo() != null ?
                        peca.getTipo().toString().toLowerCase() : "tipo";
                Color corTipo = peca.getTipo() == Orcamento.Peca.TipoServico.FUNILARIA ?
                        VERDE_TAG : AZUL_TAG;

                Paragraph tagTipoText = new Paragraph(tipoTexto)
                        .setFontSize(7)
                        .setBackgroundColor(corTipo)
                        .setPadding(4)
                        .setBorderRadius(new BorderRadius(BORDER_RADIUS_SMALL))
                        .setWidth(UnitValue.createPointValue(55))
                        .setTextAlignment(TextAlignment.CENTER);
                tagTipoCell.add(tagTipoText);
                pecaRow.addCell(tagTipoCell);

                // Tag lado
                Cell tagLadoCell = new Cell()
                        .setBorder(Border.NO_BORDER)
                        .setPadding(0);

                String ladoTexto = peca.getLado() != null && !peca.getLado().trim().isEmpty() ?
                        peca.getLado() : "geral";

                Paragraph tagLadoText = new Paragraph(ladoTexto)
                        .setFontSize(7)
                        .setBackgroundColor(AMARELO_TAG)
                        .setPadding(4)
                        .setBorderRadius(new BorderRadius(BORDER_RADIUS_SMALL))
                        .setWidth(UnitValue.createPointValue(55))
                        .setTextAlignment(TextAlignment.CENTER);
                tagLadoCell.add(tagLadoText);
                pecaRow.addCell(tagLadoCell);

                // Preço real
                String precoTexto = peca.getPreco() != null ?
                        CURRENCY_FORMAT.format(peca.getPreco()) : "R$ 0,00";

                Cell precoCell = new Cell()
                        .add(new Paragraph(precoTexto).setFontSize(9))
                        .setBorder(Border.NO_BORDER)
                        .setPadding(0)
                        .setTextAlignment(TextAlignment.RIGHT);
                pecaRow.addCell(precoCell);

                cell.add(pecaRow);
            }
        } else {
            Paragraph semPecas = new Paragraph("Nenhuma peça cadastrada")
                    .setFontSize(9)
                    .setFontColor(TEXTO_CINZA)
                    .setItalic();
            cell.add(semPecas);
        }

        cell.add(new Paragraph("\n").setMarginBottom(5));
    }

    private void adicionarTabelaMaoObra(Cell cell, Orcamento orcamento) {
        Paragraph titulo = new Paragraph("Mão de obra")
                .setFontSize(10)
                .setBold()
                .setMarginBottom(10);
        cell.add(titulo);

        if (orcamento.getMaosDeObra() != null && !orcamento.getMaosDeObra().isEmpty()) {
            for (Orcamento.MaoObra mao : orcamento.getMaosDeObra()) {
                Table maoRow = new Table(new float[]{2, 1.2f, 1})
                        .useAllAvailableWidth()
                        .setBorder(Border.NO_BORDER)
                        .setMarginBottom(8);

                // Descrição real
                String descricaoMao = mao.getDescricao() != null ?
                        mao.getDescricao() : "[não informado]";

                Cell descricaoCell = new Cell()
                        .add(new Paragraph(descricaoMao).setFontSize(9))
                        .setBorder(Border.NO_BORDER)
                        .setPadding(0);
                maoRow.addCell(descricaoCell);

                // Classificação real
                String classificacao = mao.getClassificacao() != null ?
                        mao.getClassificacao() : "padrão";

                Cell tagClassificacaoCell = new Cell()
                        .setBorder(Border.NO_BORDER)
                        .setPadding(0);

                Paragraph tagClassificacaoText = new Paragraph(classificacao)
                        .setFontSize(7)
                        .setBackgroundColor(AMARELO_TAG)
                        .setPadding(4)
                        .setBorderRadius(new BorderRadius(BORDER_RADIUS_SMALL))
                        .setWidth(UnitValue.createPointValue(55))
                        .setTextAlignment(TextAlignment.CENTER);
                tagClassificacaoCell.add(tagClassificacaoText);
                maoRow.addCell(tagClassificacaoCell);

                // Preço real
                String precoMao = mao.getPreco() != null ?
                        CURRENCY_FORMAT.format(mao.getPreco()) : "R$ 0,00";

                Cell precoCell = new Cell()
                        .add(new Paragraph(precoMao).setFontSize(9))
                        .setBorder(Border.NO_BORDER)
                        .setPadding(0)
                        .setTextAlignment(TextAlignment.RIGHT);
                maoRow.addCell(precoCell);

                cell.add(maoRow);
            }
        } else {
            Paragraph semMaoObra = new Paragraph("Nenhuma mão de obra cadastrada")
                    .setFontSize(9)
                    .setFontColor(TEXTO_CINZA)
                    .setItalic();
            cell.add(semMaoObra);
        }
    }

    private void adicionarDadosOrcamentoDireita(Cell cell, Orcamento orcamento) {
        Paragraph tituloPrincipal = new Paragraph("Dados do orçamento")
                .setFontSize(10)
                .setBold()
                .setMarginBottom(5);
        cell.add(tituloPrincipal);

        Paragraph subtitulo = new Paragraph("ÁREA DO REPARO")
                .setFontSize(9)
                .setBold()
                .setFontColor(TEXTO_CINZA)
                .setMarginBottom(15);
        cell.add(subtitulo);

        adicionarFotosAreaImpactada(cell, orcamento);
        adicionarOutrasFotosVeiculo(cell, orcamento);
        adicionarValores(cell, orcamento);
    }

    private void adicionarFotosAreaImpactada(Cell cell, Orcamento orcamento) {
        int totalFotos = orcamento.getFotosAreaImpactada() != null ?
                orcamento.getFotosAreaImpactada().size() : 0;

        Table headerFotos = new Table(new float[]{3, 1})
                .useAllAvailableWidth()
                .setBorder(Border.NO_BORDER)
                .setMarginBottom(8);

        Cell tituloCell = new Cell()
                .add(new Paragraph("Fotos da área impactada").setFontSize(10).setBold())
                .setBorder(Border.NO_BORDER);

        Cell contagemCell = new Cell()
                .add(new Paragraph(totalFotos + " / 12").setFontSize(8).setTextAlignment(TextAlignment.RIGHT))
                .setBorder(Border.NO_BORDER);

        headerFotos.addCell(tituloCell);
        headerFotos.addCell(contagemCell);
        cell.add(headerFotos);

        Table gridFotos = new Table(6)
                .useAllAvailableWidth()
                .setMarginBottom(15);

        for (int i = 0; i < 12; i++) {
            Cell fotoCell = new Cell()
                    .setBackgroundColor(CINZA_FUNDO)
                    .setHeight(35)
                    .setPadding(2)
                    .setBorder(new SolidBorder(new DeviceRgb(220, 220, 220), 0.5f))
                    .setBorderRadius(new BorderRadius(BORDER_RADIUS_SMALL));

            if (orcamento.getFotosAreaImpactada() != null &&
                    i < orcamento.getFotosAreaImpactada().size()) {
                try {
                    String caminhoFoto = orcamento.getFotosAreaImpactada().get(i);
                    ImageData imageData = ImageDataFactory.create(caminhoFoto);
                    Image foto = new Image(imageData)
                            .setWidth(UnitValue.createPercentValue(100))
                            .setHeight(35);
                    fotoCell.add(foto);
                } catch (Exception e) {
                    log.warn("Erro ao carregar foto {}: {}", i, e.getMessage());
                }
            }

            gridFotos.addCell(fotoCell);
        }

        cell.add(gridFotos);
    }

    private void adicionarOutrasFotosVeiculo(Cell cell, Orcamento orcamento) {
        Paragraph titulo = new Paragraph("OUTRAS FOTOS DO VEÍCULO")
                .setFontSize(9)
                .setBold()
                .setFontColor(TEXTO_CINZA)
                .setMarginBottom(12);
        cell.add(titulo);

        adicionarSecaoFotosVeiculo(cell, "Frente", orcamento.getFrenteFotos());
        adicionarSecaoFotosVeiculo(cell, "Lateral direita", orcamento.getLateralDireitaFotos());
        adicionarSecaoFotosVeiculo(cell, "Traseira", orcamento.getTraseiraFotos());
        adicionarSecaoFotosVeiculo(cell, "Lateral esquerda", orcamento.getLateralEsquerdaFotos());
    }

    private void adicionarSecaoFotosVeiculo(Cell cell, String titulo,
                                            java.util.List<Orcamento.FotoVeiculo> fotos) {
        int totalFotos = fotos != null ? fotos.size() : 0;

        Table headerSecao = new Table(new float[]{3, 1})
                .useAllAvailableWidth()
                .setBorder(Border.NO_BORDER)
                .setMarginBottom(5);

        Cell tituloCell = new Cell()
                .add(new Paragraph(titulo).setFontSize(9).setBold())
                .setBorder(Border.NO_BORDER);

        Cell contagemCell = new Cell()
                .add(new Paragraph(totalFotos + " / 2")
                        .setFontSize(8)
                        .setTextAlignment(TextAlignment.RIGHT))
                .setBorder(Border.NO_BORDER);

        headerSecao.addCell(tituloCell);
        headerSecao.addCell(contagemCell);
        cell.add(headerSecao);

        Table gridFotos = new Table(2)
                .useAllAvailableWidth()
                .setMarginBottom(12);

        for (int i = 0; i < 2; i++) {
            Cell fotoCell = new Cell()
                    .setBackgroundColor(CINZA_FUNDO)
                    .setHeight(60)
                    .setPadding(2)
                    .setBorder(new SolidBorder(new DeviceRgb(220, 220, 220), 0.5f))
                    .setBorderRadius(new BorderRadius(BORDER_RADIUS_SMALL));

            if (fotos != null && i < fotos.size()) {
                try {
                    ImageData imageData = ImageDataFactory.create(fotos.get(i).getCaminhoArquivo());
                    Image foto = new Image(imageData)
                            .setWidth(UnitValue.createPercentValue(100))
                            .setHeight(60);
                    fotoCell.add(foto);
                } catch (Exception e) {
                    log.warn("Erro ao carregar foto {}: {}", titulo, e.getMessage());
                }
            }

            gridFotos.addCell(fotoCell);
        }

        cell.add(gridFotos);
    }

    private void adicionarValores(Cell cell, Orcamento orcamento) {
        Div valoresBox = new Div()
                .setBackgroundColor(CINZA_FUNDO)
                .setPadding(15)
                .setMarginTop(10)
                .setBorderRadius(new BorderRadius(BORDER_RADIUS));

        // Valores reais
        String subtotal = orcamento.getSubtotal() != null ?
                CURRENCY_FORMAT.format(orcamento.getSubtotal()) : "R$ 0,00";
        String valorEstudado = orcamento.getValorEstudado() != null ?
                CURRENCY_FORMAT.format(orcamento.getValorEstudado()) : "R$ 0,00";
        String valorVistoria = orcamento.getValorVistoria() != null ?
                CURRENCY_FORMAT.format(orcamento.getValorVistoria()) : "R$ 0,00";

        adicionarLinhaValor(valoresBox, "Subtotal", subtotal);
        adicionarLinhaValor(valoresBox, "Valor estudado", valorEstudado);
        adicionarLinhaValor(valoresBox, "Valor de vistoria", valorVistoria);

        cell.add(valoresBox);

        Div entradaBox = new Div()
                .setBackgroundColor(BRANCO)
                .setPadding(15)
                .setMarginTop(10)
                .setBorder(new SolidBorder(CINZA_FUNDO, 2))
                .setBorderRadius(new BorderRadius(BORDER_RADIUS));

        Table entradaTable = new Table(new float[]{2, 1})
                .useAllAvailableWidth()
                .setBorder(Border.NO_BORDER);

        Cell labelCell = new Cell()
                .add(new Paragraph("Entrada").setFontSize(12).setBold())
                .setBorder(Border.NO_BORDER);

        // Entrada real
        String valorEntrada = orcamento.getEntrada() != null ?
                CURRENCY_FORMAT.format(orcamento.getEntrada()) : "R$ 0,00";

        Cell valorCell = new Cell()
                .add(new Paragraph(valorEntrada)
                        .setFontSize(12)
                        .setBold()
                        .setTextAlignment(TextAlignment.RIGHT))
                .setBorder(Border.NO_BORDER);

        entradaTable.addCell(labelCell);
        entradaTable.addCell(valorCell);
        entradaBox.add(entradaTable);

        Paragraph prazo = new Paragraph("Em até 60 sem juros")
                .setFontSize(8)
                .setFontColor(TEXTO_CINZA)
                .setMarginTop(5);
        entradaBox.add(prazo);

        cell.add(entradaBox);
    }

    private void adicionarLinhaValor(Div container, String label, String valor) {
        Table linha = new Table(new float[]{2, 1})
                .useAllAvailableWidth()
                .setBorder(Border.NO_BORDER)
                .setMarginBottom(8);

        Cell labelCell = new Cell()
                .add(new Paragraph(label).setFontSize(9))
                .setBorder(Border.NO_BORDER);

        Cell valorCell = new Cell()
                .add(new Paragraph(valor).setFontSize(9).setTextAlignment(TextAlignment.RIGHT))
                .setBorder(Border.NO_BORDER);

        linha.addCell(labelCell);
        linha.addCell(valorCell);
        container.add(linha);
    }


    private void adicionarRodapeSeparado(Document document) {
        Div rodapeContainer = new Div()
                .setMargin(15)
                .setMarginTop(20);

        Div rodape = new Div()
                .setBackgroundColor(CINZA_FUNDO)
                .setPadding(20)
                .setBorderRadius(new BorderRadius(BORDER_RADIUS));

        Table categorias = new Table(5)
                .useAllAvailableWidth()
                .setFontSize(7)
                .setBorder(Border.NO_BORDER);

        String[] titulos = {"Genuína", "Original", "Reposição", "Restaurada", "Desmontagem"};
        String[] descricoes = {
                "São peças fornecidas pelo fabricante original diretamente para a montadora",
                "Fabricadas pelo mesmo fornecedor das peças genuínas, mas vendidas por revendedores não autorizados",
                "São peças feitas por outros fabricantes para substituir as originais",
                "A peça passará pelo processo de recuperação permitindo sua reutilização sem a necessidade de troca",
                "A peça não foi impactada, mas será desmontada para a execução do reparo e depois montada nas mesmas condições"
        };

        for (int i = 0; i < 5; i++) {
            Cell cell = new Cell()
                    .add(new Paragraph(titulos[i]).setBold().setMarginBottom(3).setFontSize(8).setFontColor(AZUL_ESCURO))
                    .add(new Paragraph(descricoes[i]).setFontSize(7).setFontColor(TEXTO_CINZA))
                    .setBorder(Border.NO_BORDER)
                    .setPaddingRight(10);
            categorias.addCell(cell);
        }

        rodape.add(categorias);
        rodapeContainer.add(rodape);
        document.add(rodapeContainer);
    }

    public void salvarPdfEmArquivo(Orcamento orcamento, String caminhoArquivo) throws IOException {
        ByteArrayOutputStream baos = gerarPdfOrcamento(orcamento);
        try (FileOutputStream fos = new FileOutputStream(caminhoArquivo)) {
            baos.writeTo(fos);
        }
        log.info("PDF salvo em: {}", caminhoArquivo);
    }
}