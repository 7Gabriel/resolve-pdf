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
    private static final float BORDER_RADIUS_LARGE = 16f;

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

            // Container branco com efeito de sobreposição
            adicionarContainerComOverlap(document, orcamento);

            // Rodapé separado


        } finally {
            document.close();
        }

        return baos;
    }

    private void adicionarCabecalho(Document document) {
        Div cabecalho = new Div()
                .setBackgroundColor(AZUL_ESCURO)
                .setPaddingLeft(20)
                .setPaddingRight(20)
                .setPaddingTop(8)      // ← Mais compacto
                .setPaddingBottom(15);

        Table headerTable = new Table(new float[]{2, 3})
                .useAllAvailableWidth()
                .setBorder(Border.NO_BORDER);

        Cell logoCell = new Cell()
                .setBorder(Border.NO_BORDER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);

        Paragraph logoText = new Paragraph("PortoServiço")
                .setFontColor(BRANCO).setFontSize(20)
                .setBold()
                .setMargin(0);

        Paragraph slogan = new Paragraph()
                .setFontColor(BRANCO)
                .setFontSize(19)
                .setMarginBottom(7)
                .setMarginTop(10);

        slogan.add(new Text("Tudo evolui, o jeito de "));
        slogan.add(new Text("reparar").setBold());
        slogan.add(new Text("\no seu carro também."));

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
                Image carImage = new Image(imageData).setWidth(120).setAutoScale(true);
                imagemCell.add(carImage);
            }
        } catch (Exception e) {
            log.warn("Imagem do cabeçalho não encontrada");
        }

        headerTable.addCell(logoCell);
        headerTable.addCell(imagemCell);
        cabecalho.add(headerTable);
        document.add(cabecalho);
    }

    private void adicionarContainerComOverlap(Document document, Orcamento orcamento) {
        // Div container com margem negativa para criar overlap
        Div containerWrapper = new Div()
                .setMarginTop(-20); // Margem negativa para sobrepor o cabeçalho


        Div container = new Div()
                .setBackgroundColor(BRANCO)
                .setPadding(15)
                .setBorderRadius(new BorderRadius(BORDER_RADIUS_LARGE))
                .setBorder(new SolidBorder(new DeviceRgb(230, 230, 230), 1)); // Borda sutil para destaque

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
        adicionarDataVistoria(colunaEsquerda, orcamento); // NOVO: Adicionar data da vistoria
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

        // Rodapé dentro do container
        adicionarRodapeDentroContainer(container);

        containerWrapper.add(container);
        document.add(containerWrapper);
    }

    private void adicionarDetalhesOrcamento(Cell cell, Orcamento orcamento) {
        Paragraph titulo = new Paragraph("DETALHES DO DOCUMENTO")
                .setFontSize(8)
                .setBold()
                .setFontColor(TEXTO_CINZA)
                .setMarginTop(0)
                .setMarginBottom(8);
        cell.add(titulo);

        String numeroOS = orcamento.getNumeroOrdemServico() != null ?
                orcamento.getNumeroOrdemServico() : "[não informado]";

        // AJUSTE: Adicionar emoji 📍 antes de "Orçamento"
        Paragraph orcamentoNum = new Paragraph()
                .setFontSize(8)
                .add(new Text("📍 Orçamento: ").setFontColor(AZUL_LINK).setBold()) // Mudado para AZUL_LINK
                .add(new Text(numeroOS).setFontColor(AZUL_LINK).setBold())
                .setMarginBottom(3);
        cell.add(orcamentoNum);

        // AJUSTE: Adicionar emoji 🏢 antes do ponto-oficina e quebra de linha apropriada
        Paragraph pontoOficina = new Paragraph()
                .setFontSize(8)
                .setFontColor(TEXTO_CINZA)
                .add("🏢 [ponto-oficina]\n")
                .add("   [branch-address]")
                .setMarginBottom(8);
        cell.add(pontoOficina);
    }

    private void adicionarDadosOrcamentoEsquerda(Cell cell, Orcamento orcamento) {
        Paragraph titulo = new Paragraph("Dados do orçamento")
                .setFontSize(10)
                .setBold()
                .setMarginBottom(5);
        cell.add(titulo);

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
                .setFontSize(8)
                .setFontColor(TEXTO_CINZA)
                .add("Número da ordem de serviço: " + numeroOS + "\n")
                .add("Nome do solicitante: " + nomeCliente + "\n")
                .add("Informações do veículo:\n")
                .add("  (placa): " + placa + "\n")
                .add("  (marca modelo): " + marcaModelo + "\n")
                .add("  (ano): " + ano + "\n")
                .setMarginBottom(6);
        cell.add(dados);
    }

    // NOVO MÉTODO: Adicionar campo "Data da vistoria"
    private void adicionarDataVistoria(Cell cell, Orcamento orcamento) {
        String dataVistoria = orcamento.getDataVistoria() != null ?
                orcamento.getDataVistoria().format(DATE_FORMAT) : "[data]";

        Paragraph dataVistoriaP = new Paragraph()
                .setFontSize(8)
                .add(new Text("Data da vistoria: ").setFontColor(TEXTO_CINZA))
                .add(new Text(dataVistoria).setFontColor(AZUL_LINK).setBold())
                .setMarginBottom(8);
        cell.add(dataVistoriaP);
    }

    private void adicionarDescricaoReparo(Cell cell, Orcamento orcamento) {
        Paragraph titulo = new Paragraph("Descrição de reparo:")
                .setFontSize(9)
                .setBold()
                .setMarginBottom(3);
        cell.add(titulo);

        Paragraph descricaoLabel = new Paragraph("Descrição detalhada da área que precisa ser reparada")
                .setFontSize(7)
                .setFontColor(TEXTO_CINZA)
                .setMarginBottom(3);
        cell.add(descricaoLabel);

        Div descricaoBox = new Div()
                .setBackgroundColor(CINZA_FUNDO)
                .setPadding(8)
                .setMinHeight(40)
                .setMarginBottom(8)
                .setBorderRadius(new BorderRadius(BORDER_RADIUS_SMALL));

        String descricaoTexto = orcamento.getDescricaoReparo() != null &&
                !orcamento.getDescricaoReparo().trim().isEmpty() ?
                orcamento.getDescricaoReparo() :
                "Aguardando descrição detalhada do reparo.";

        Paragraph descricao = new Paragraph(descricaoTexto).setFontSize(8);
        descricaoBox.add(descricao);
        cell.add(descricaoBox);
    }

    private void adicionarTabelaPecas(Cell cell, Orcamento orcamento) {
        Paragraph titulo = new Paragraph("Peças")
                .setFontSize(9)
                .setBold()
                .setMarginBottom(6);
        cell.add(titulo);

        if (orcamento.getPecas() != null && !orcamento.getPecas().isEmpty()) {
            for (Orcamento.Peca peca : orcamento.getPecas()) {
                Table pecaRow = new Table(new float[]{2, 1.2f, 1.2f, 1})
                        .useAllAvailableWidth()
                        .setBorder(Border.NO_BORDER)
                        .setMarginBottom(4);

                String nomePeca = peca.getNome() != null ? peca.getNome() : "[não informado]";
                Cell nomePecaCell = new Cell()
                        .add(new Paragraph(nomePeca).setFontSize(8))
                        .setBorder(Border.NO_BORDER)
                        .setPadding(0);
                pecaRow.addCell(nomePecaCell);

                Cell tagTipoCell = new Cell()
                        .setBorder(Border.NO_BORDER)
                        .setPadding(0);

                String tipoTexto = peca.getTipo() != null ?
                        peca.getTipo().toString().toLowerCase() : "tipo";
                Color corTipo = peca.getTipo() == Orcamento.Peca.TipoServico.FUNILARIA ?
                        VERDE_TAG : AZUL_TAG;

                Paragraph tagTipoText = new Paragraph(tipoTexto)
                        .setFontSize(6)
                        .setBackgroundColor(corTipo)
                        .setPadding(3)
                        .setBorderRadius(new BorderRadius(BORDER_RADIUS_SMALL))
                        .setWidth(UnitValue.createPointValue(50))
                        .setTextAlignment(TextAlignment.CENTER);
                tagTipoCell.add(tagTipoText);
                pecaRow.addCell(tagTipoCell);

                Cell tagLadoCell = new Cell()
                        .setBorder(Border.NO_BORDER)
                        .setPadding(0);

                String ladoTexto = peca.getLado() != null && !peca.getLado().trim().isEmpty() ?
                        peca.getLado() : "geral";

                Paragraph tagLadoText = new Paragraph(ladoTexto)
                        .setFontSize(6)
                        .setBackgroundColor(AMARELO_TAG)
                        .setPadding(3)
                        .setBorderRadius(new BorderRadius(BORDER_RADIUS_SMALL))
                        .setWidth(UnitValue.createPointValue(50))
                        .setTextAlignment(TextAlignment.CENTER);
                tagLadoCell.add(tagLadoText);
                pecaRow.addCell(tagLadoCell);

                String precoTexto = peca.getPreco() != null ?
                        CURRENCY_FORMAT.format(peca.getPreco()) : "R$ 0,00";

                Cell precoCell = new Cell()
                        .add(new Paragraph(precoTexto).setFontSize(8))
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

        cell.add(new Paragraph("\n").setMarginBottom(3));
    }

    private void adicionarTabelaMaoObra(Cell cell, Orcamento orcamento) {
        Paragraph titulo = new Paragraph("Mão de obra")
                .setFontSize(9)
                .setBold()
                .setMarginBottom(6);
        cell.add(titulo);

        if (orcamento.getMaosDeObra() != null && !orcamento.getMaosDeObra().isEmpty()) {
            for (Orcamento.MaoObra mao : orcamento.getMaosDeObra()) {
                Table maoRow = new Table(new float[]{2, 1.2f, 1})
                        .useAllAvailableWidth()
                        .setBorder(Border.NO_BORDER)
                        .setMarginBottom(4);

                String descricaoMao = mao.getDescricao() != null ?
                        mao.getDescricao() : "[não informado]";

                Cell descricaoCell = new Cell()
                        .add(new Paragraph(descricaoMao).setFontSize(9))
                        .setBorder(Border.NO_BORDER)
                        .setPadding(0);
                maoRow.addCell(descricaoCell);

                String classificacao = mao.getClassificacao() != null ?
                        mao.getClassificacao() : "padrão";

                Cell tagClassificacaoCell = new Cell()
                        .setBorder(Border.NO_BORDER)
                        .setPadding(0);

                Paragraph tagClassificacaoText = new Paragraph(classificacao)
                        .setFontSize(6)
                        .setBackgroundColor(AMARELO_TAG)
                        .setPadding(3)
                        .setBorderRadius(new BorderRadius(BORDER_RADIUS_SMALL))
                        .setWidth(UnitValue.createPointValue(50))
                        .setTextAlignment(TextAlignment.CENTER);
                tagClassificacaoCell.add(tagClassificacaoText);
                maoRow.addCell(tagClassificacaoCell);

                String precoMao = mao.getPreco() != null ?
                        CURRENCY_FORMAT.format(mao.getPreco()) : "R$ 0,00";

                Cell precoCell = new Cell()
                        .add(new Paragraph(precoMao).setFontSize(8))
                        .setBorder(Border.NO_BORDER)
                        .setPadding(0)
                        .setTextAlignment(TextAlignment.RIGHT);
                maoRow.addCell(precoCell);

                cell.add(maoRow);
            }
        } else {
            Paragraph semMaoObra = new Paragraph("Nenhuma mão de obra cadastrada")
                    .setFontSize(8)
                    .setFontColor(TEXTO_CINZA)
                    .setItalic();
            cell.add(semMaoObra);
        }
    }

    private void adicionarDadosOrcamentoDireita(Cell cell, Orcamento orcamento) {
        Paragraph tituloPrincipal = new Paragraph("Dados do orçamento")
                .setFontSize(9)
                .setBold()
                .setMarginBottom(3);
        cell.add(tituloPrincipal);

        Paragraph subtitulo = new Paragraph("ÁREA DO REPARO")
                .setFontSize(8)
                .setBold()
                .setFontColor(TEXTO_CINZA)
                .setMarginBottom(8);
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
                .setMarginBottom(4);

        Cell tituloCell = new Cell()
                .add(new Paragraph("Fotos da área impactada").setFontSize(9).setBold())
                .setBorder(Border.NO_BORDER);

        Cell contagemCell = new Cell()
                .add(new Paragraph(totalFotos + " / 12").setFontSize(7).setTextAlignment(TextAlignment.RIGHT))
                .setBorder(Border.NO_BORDER);

        headerFotos.addCell(tituloCell);
        headerFotos.addCell(contagemCell);
        cell.add(headerFotos);

        Table gridFotos = new Table(6)
                .useAllAvailableWidth()
                .setMarginBottom(8);

        for (int i = 0; i < 12; i++) {
            Cell fotoCell = new Cell()
                    .setBackgroundColor(CINZA_FUNDO)
                    .setHeight(30)
                    .setPadding(1)
                    .setBorder(new SolidBorder(new DeviceRgb(220, 220, 220), 0.5f))
                    .setBorderRadius(new BorderRadius(BORDER_RADIUS));

            if (orcamento.getFotosAreaImpactada() != null &&
                    i < orcamento.getFotosAreaImpactada().size()) {
                try {
                    String caminhoFoto = orcamento.getFotosAreaImpactada().get(i);
                    ImageData imageData = ImageDataFactory.create(caminhoFoto);
                    Image foto = new Image(imageData)
                            .setWidth(UnitValue.createPercentValue(100))
                            .setHeight(30);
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
                .setFontSize(8)
                .setBold()
                .setFontColor(TEXTO_CINZA)
                .setMarginBottom(6);
        cell.add(titulo);

        // Div com fundo cinza para envolver as fotos
        Div fundoCinza = new Div()
                .setBackgroundColor(CINZA_FUNDO)
                .setPadding(10)
                .setBorderRadius(new BorderRadius(BORDER_RADIUS));

        // Layout em 2 colunas para as seções
        Table layoutFotos = new Table(2)
                .useAllAvailableWidth()
                .setBorder(Border.NO_BORDER);

        // Coluna 1: Frente
        Cell colunaFrente = new Cell()
                .setBorder(Border.NO_BORDER)
                .setPaddingRight(6);
        adicionarSecaoFotosVeiculoCompacta(colunaFrente, "Frente", orcamento.getFrenteFotos());
        layoutFotos.addCell(colunaFrente);

        // Coluna 2: Lateral direita
        Cell colunaLateralDir = new Cell()
                .setBorder(Border.NO_BORDER)
                .setPaddingLeft(6);
        adicionarSecaoFotosVeiculoCompacta(colunaLateralDir, "Lateral direita", orcamento.getLateralDireitaFotos());
        layoutFotos.addCell(colunaLateralDir);

        // Coluna 1: Traseira
        Cell colunaTraseira = new Cell()
                .setBorder(Border.NO_BORDER)
                .setPaddingRight(6);
        adicionarSecaoFotosVeiculoCompacta(colunaTraseira, "Traseira", orcamento.getTraseiraFotos());
        layoutFotos.addCell(colunaTraseira);

        // Coluna 2: Lateral esquerda
        Cell colunaLateralEsq = new Cell()
                .setBorder(Border.NO_BORDER)
                .setPaddingLeft(6);
        adicionarSecaoFotosVeiculoCompacta(colunaLateralEsq, "Lateral esquerda", orcamento.getLateralEsquerdaFotos());
        layoutFotos.addCell(colunaLateralEsq);

        fundoCinza.add(layoutFotos);
        cell.add(fundoCinza);
    }

    private void adicionarSecaoFotosVeiculoCompacta(Cell cell, String titulo,
                                                    java.util.List<Orcamento.FotoVeiculo> fotos) {
        int totalFotos = fotos != null ? fotos.size() : 0;

        // Cabeçalho da seção
        Table headerSecao = new Table(new float[]{2, 1})
                .useAllAvailableWidth()
                .setBorder(Border.NO_BORDER)
                .setMarginBottom(3);

        Cell tituloCell = new Cell()
                .add(new Paragraph(titulo).setFontSize(8).setBold())
                .setBorder(Border.NO_BORDER);

        Cell contagemCell = new Cell()
                .add(new Paragraph(totalFotos + " / " + totalFotos)
                        .setFontSize(7)
                        .setTextAlignment(TextAlignment.RIGHT))
                .setBorder(Border.NO_BORDER);

        headerSecao.addCell(tituloCell);
        headerSecao.addCell(contagemCell);
        cell.add(headerSecao);

        if (fotos != null && !fotos.isEmpty()) {
            int fotosPerRow = Math.min(3, totalFotos);
            int numRows = (int) Math.ceil((double) totalFotos / fotosPerRow);

            for (int row = 0; row < numRows; row++) {
                Table gridFotos = new Table(fotosPerRow)
                        .useAllAvailableWidth()
                        .setMarginBottom(3);

                for (int col = 0; col < fotosPerRow; col++) {
                    int fotoIndex = row * fotosPerRow + col;

                    if (fotoIndex < totalFotos) {
                        Cell fotoCell = new Cell()
                                .setBackgroundColor(BRANCO) // Mudado de CINZA_FUNDO para BRANCO
                                .setHeight(35)
                                .setPadding(1)
                                .setBorder(new SolidBorder(new DeviceRgb(220, 220, 220), 0.5f))
                                .setBorderRadius(new BorderRadius(BORDER_RADIUS_SMALL));

                        try {
                            ImageData imageData = ImageDataFactory.create(fotos.get(fotoIndex).getCaminhoArquivo());
                            Image foto = new Image(imageData)
                                    .setWidth(UnitValue.createPercentValue(100))
                                    .setHeight(35);
                            fotoCell.add(foto);
                        } catch (Exception e) {
                            log.warn("Erro ao carregar foto {}: {}", titulo, e.getMessage());
                        }

                        gridFotos.addCell(fotoCell);
                    } else {
                        // Célula vazia para manter o grid
                        Cell emptyCell = new Cell()
                                .setBorder(Border.NO_BORDER);
                        gridFotos.addCell(emptyCell);
                    }
                }

                cell.add(gridFotos);
            }
        } else {
            // Sem fotos - mostra placeholder
            Paragraph semFotos = new Paragraph("Nenhuma foto disponível")
                    .setFontSize(7)
                    .setFontColor(TEXTO_CINZA)
                    .setItalic()
                    .setMarginBottom(6);
            cell.add(semFotos);
        }

        // Espaçamento entre seções
        cell.add(new Paragraph("").setMarginBottom(6));
    }

    private void adicionarValores(Cell cell, Orcamento orcamento) {
        Div valoresBox = new Div()
                .setPadding(10)
                .setMarginTop(6)
                .setBorderRadius(new BorderRadius(BORDER_RADIUS));

        // Valores reais
        String subtotal = orcamento.getSubtotal() != null ?
                CURRENCY_FORMAT.format(orcamento.getSubtotal()) : "R$ 0,00";
        String valorEstudado = orcamento.getValorAtualizado() != null ?
                CURRENCY_FORMAT.format(orcamento.getValorAtualizado()) : "R$ 0,00";
        String valorVistoria = orcamento.getValorEntrada() != null ?
                CURRENCY_FORMAT.format(orcamento.getValorEntrada()) : "R$ 0,00";

        adicionarLinhaValor(valoresBox, new Text("Subtotal").setBold().getText(), subtotal);
        adicionarLinhaValor(valoresBox, "Valor atualizado", valorEstudado);
        adicionarLinhaValor(valoresBox, "Valor de entrada", valorVistoria);

        cell.add(valoresBox);

        Div entradaBox = new Div()
                .setBackgroundColor(BRANCO)
                .setPadding(10)
                .setMarginTop(6)
                .setBorder(new SolidBorder(CINZA_FUNDO, 2))
                .setBorderRadius(new BorderRadius(BORDER_RADIUS));

        Table entradaTable = new Table(new float[]{2, 1})
                .useAllAvailableWidth()
                .setBorder(Border.NO_BORDER);

        Cell labelCell = new Cell()
                .add(new Paragraph("Entrada").setFontSize(11).setBold())
                .setBorder(Border.NO_BORDER);

        // Entrada real
        String valorEntrada = orcamento.getEntrada() != null ?
                CURRENCY_FORMAT.format(orcamento.getEntrada()) : "R$ 0,00";

        Cell valorCell = new Cell()
                .add(new Paragraph(valorEntrada)
                        .setFontSize(11)
                        .setBold()
                        .setTextAlignment(TextAlignment.RIGHT))
                .setBorder(Border.NO_BORDER);

        entradaTable.addCell(labelCell);
        entradaTable.addCell(valorCell);
        entradaBox.add(entradaTable);

        Paragraph prazo = new Paragraph("Em até 60 sem juros")
                .setFontSize(7)
                .setFontColor(TEXTO_CINZA)
                .setMarginTop(3);
        entradaBox.add(prazo);

        cell.add(entradaBox);
    }

    private void adicionarLinhaValor(Div container, String label, String valor) {
        Table linha = new Table(new float[]{2, 1})
                .useAllAvailableWidth()
                .setBorder(Border.NO_BORDER)
                .setMarginBottom(5);

        Cell labelCell = new Cell()
                .add(new Paragraph(label).setFontSize(8))
                .setBorder(Border.NO_BORDER);

        Cell valorCell = new Cell()
                .add(new Paragraph(valor).setFontSize(8).setTextAlignment(TextAlignment.RIGHT))
                .setBorder(Border.NO_BORDER);

        linha.addCell(labelCell);
        linha.addCell(valorCell);
        container.add(linha);
    }


    private void adicionarRodapeDentroContainer(Div container) {
        // Espaçamento antes do rodapé
        Div espacamento = new Div()
                .setMarginTop(15);
        container.add(espacamento);

        // Table com 5 colunas para os cards
        Table categorias = new Table(5)
                .useAllAvailableWidth()
                .setBorder(Border.NO_BORDER);

        String[] titulos = {"Genuína", "Original", "Reposição", "Restaurada", "Desmontagem"};
        String[] descricoes = {
                "São peças fornecidas pelo fabricante original diretamente para a montadora. Geralmente são vendidas em concessionárias e vêm com o logotipo da marca do veículo.",
                "Fabricadas pelo mesmo fornecedor das peças genuínas, mas vendidas por revendedores independentes. Não trazem o logótipo da montadora, mas mantêm a mesma qualidade e especificações.",
                "São peças feitas por outros fabricantes para substituir as originais.",
                "A peça passará pelo processo de recuperação, permitindo sua reutilização sem a necessidade de troca.",
                "A peça não foi impactada, mas será desmontada para a execução do reparo e depois montada nas mesmas condições."
        };

        for (int i = 0; i < 5; i++) {
            // Criar um card individual para cada categoria
            Div card = new Div()
                    .setBackgroundColor(CINZA_FUNDO)
                    .setPadding(10)
                    .setBorderRadius(new BorderRadius(BORDER_RADIUS));

            // Título do card em azul
            Paragraph titulo = new Paragraph(titulos[i])
                    .setBold()
                    .setFontSize(8)
                    .setFontColor(AZUL_LINK)
                    .setMarginBottom(5);

            // Descrição do card em cinza
            Paragraph descricao = new Paragraph(descricoes[i])
                    .setFontSize(6)
                    .setFontColor(TEXTO_CINZA)
                    .setMargin(0);

            card.add(titulo);
            card.add(descricao);

            // Criar célula com padding para espaçamento entre cards
            Cell cardCell = new Cell()
                    .add(card)
                    .setBorder(Border.NO_BORDER)
                    .setPaddingRight(i < 4 ? 2 : 0) // Espaçamento entre cards, exceto o último
                    .setPaddingLeft(i > 0 ? 2 : 0); // Espaçamento entre cards, exceto o primeiro

            categorias.addCell(cardCell);
        }

        container.add(categorias);
    }

    public void salvarPdfEmArquivo(Orcamento orcamento, String caminhoArquivo) throws IOException {
        ByteArrayOutputStream baos = gerarPdfOrcamento(orcamento);
        try (FileOutputStream fos = new FileOutputStream(caminhoArquivo)) {
            baos.writeTo(fos);
        }
        log.info("PDF salvo em: {}", caminhoArquivo);
    }
}