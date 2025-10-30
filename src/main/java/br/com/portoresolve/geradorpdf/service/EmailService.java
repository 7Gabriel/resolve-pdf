package br.com.portoresolve.geradorpdf.service;

import br.com.portoresolve.geradorpdf.model.Orcamento;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Serviço responsável pelo envio de emails com PDF anexado
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final PdfGeneratorService pdfGeneratorService;

    /**
     * Envia o orçamento por email com o PDF anexado
     *
     * @param destinatario Email do destinatário
     * @param orcamento    Dados do orçamento
     * @throws MessagingException
     * @throws IOException
     */
    public void enviarOrcamentoPorEmail(String destinatario, Orcamento orcamento)
            throws MessagingException, IOException {

        log.info("Iniciando envio de email para: {}", destinatario);

        // Gera o PDF
        ByteArrayOutputStream pdfBytes = pdfGeneratorService.gerarPdfOrcamento(orcamento);

        // Cria a mensagem
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        // Configurações do email
        helper.setTo(destinatario);
        helper.setSubject("Orçamento Porto Serviço - " + orcamento.getPlaca());
        helper.setFrom("noreply@portoservico.com.br");

        // Corpo do email em HTML
        String corpoEmail = construirCorpoEmail(orcamento);
        helper.setText(corpoEmail, true);

        // Anexa o PDF
        String nomeArquivo = String.format("orcamento_%s_%s.pdf",
                orcamento.getPlaca().replace("-", ""),
                orcamento.getNumeroOrdemServico());

        helper.addAttachment(nomeArquivo,
                new ByteArrayResource(pdfBytes.toByteArray()));

        // Envia o email
        mailSender.send(message);

        log.info("Email enviado com sucesso para: {}", destinatario);
    }

    /**
     * Constrói o corpo do email em HTML
     */
    private String construirCorpoEmail(Orcamento orcamento) {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            line-height: 1.6;
                            color: #333;
                        }
                        .container {
                            max-width: 600px;
                            margin: 0 auto;
                            padding: 20px;
                        }
                        .header {
                            background-color: #001F80;
                            color: white;
                            padding: 20px;
                            text-align: center;
                            border-radius: 5px 5px 0 0;
                        }
                        .content {
                            background-color: #f9f9f9;
                            padding: 20px;
                            border-radius: 0 0 5px 5px;
                        }
                        .info-box {
                            background-color: white;
                            padding: 15px;
                            margin: 15px 0;
                            border-left: 4px solid #001F80;
                        }
                        .footer {
                            text-align: center;
                            margin-top: 20px;
                            font-size: 12px;
                            color: #666;
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>🚗 Porto Serviço</h1>
                            <p>Tudo evolui, o jeito de reparar o seu carro também.</p>
                        </div>
                
                        <div class="content">
                            <h2>Olá, %s!</h2>
                
                            <p>Segue em anexo o orçamento para o reparo do seu veículo.</p>
                
                            <div class="info-box">
                                <h3>Detalhes do Orçamento</h3>
                                <p><strong>Ordem de Serviço:</strong> %s</p>
                                <p><strong>Veículo:</strong> %s</p>
                                <p><strong>Placa:</strong> %s</p>
                                <p><strong>Data de Expiração:</strong> %s</p>
                            </div>
                
                            <div class="info-box">
                                <h3>Valores</h3>
                                <p><strong>Subtotal:</strong> R$ %s</p>
                                <p><strong>Valor Estudado:</strong> R$ %s</p>
                                <p><strong>Entrada:</strong> R$ %s</p>
                                <p style="color: #4CAF50; font-weight: bold;">💳 Em até 60x sem juros</p>
                            </div>
                
                            <p>O orçamento completo com todas as especificações está disponível no PDF anexo.</p>
                
                            <p>Em caso de dúvidas, entre em contato conosco:</p>
                            <ul>
                                <li>📞 Telefone: (11) 3003-XXXX</li>
                                <li>📧 Email: contato@portoservico.com.br</li>
                                <li>🌐 Site: www.portoservico.com.br</li>
                            </ul>
                
                            <p>Aguardamos sua resposta!</p>
                
                            <p><strong>Equipe Porto Serviço</strong></p>
                        </div>
                
                        <div class="footer">
                            <p>Este é um email automático, por favor não responda.</p>
                            <p>&copy; 2025 Porto Serviço - Todos os direitos reservados</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(
                orcamento.getNomeClienteProprietario(),
                orcamento.getNumeroOrdemServico(),
                orcamento.getMarcaModelo(),
                orcamento.getPlaca(),
                orcamento.getDataExpiracao() != null ?
                        orcamento.getDataExpiracao().toString() : "N/A",
                orcamento.getSubtotal() != null ? orcamento.getSubtotal().toString() : "0,00",
                orcamento.getValorAtualizado() != null ? orcamento.getValorAtualizado().toString() : "0,00",
                orcamento.getEntrada() != null ? orcamento.getEntrada().toString() : "0,00"
        );
    }

    /**
     * Envia email para múltiplos destinatários
     */
    public void enviarOrcamentoParaMultiplosDestinatarios(
            String[] destinatarios,
            Orcamento orcamento) throws MessagingException, IOException {

        log.info("Enviando orçamento para {} destinatários", destinatarios.length);

        for (String destinatario : destinatarios) {
            try {
                enviarOrcamentoPorEmail(destinatario, orcamento);
            } catch (Exception e) {
                log.error("Erro ao enviar email para: " + destinatario, e);
                // Continua enviando para os demais
            }
        }
    }
}