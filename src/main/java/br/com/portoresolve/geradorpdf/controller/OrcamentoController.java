package br.com.portoresolve.geradorpdf.controller;

import br.com.portoresolve.geradorpdf.model.Orcamento;
import br.com.portoresolve.geradorpdf.service.EmailService;
import br.com.portoresolve.geradorpdf.service.PdfGeneratorService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Controller REST para geração e envio de orçamentos
 */
@Slf4j
@RestController
@RequestMapping("/api/orcamentos")
@RequiredArgsConstructor
public class OrcamentoController {

    private final PdfGeneratorService pdfGeneratorService;
    private final EmailService emailService;

    /**
     * Endpoint para gerar o PDF do orçamento
     * <p>
     * POST /api/orcamentos/gerar-pdf
     *
     * @param orcamento Dados do orçamento
     * @return PDF gerado
     */
    @PostMapping("/gerar-pdf")
    public ResponseEntity<byte[]> gerarPdf(@RequestBody Orcamento orcamento) {
        try {
            log.info("Gerando PDF para orçamento: {}", orcamento.getNumeroOrdemServico());

            ByteArrayOutputStream pdfBytes = pdfGeneratorService.gerarPdfOrcamento(orcamento);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("filename",
                    String.format("orcamento_%s.pdf", orcamento.getPlaca().replace("-", "")));

            return new ResponseEntity<>(pdfBytes.toByteArray(), headers, HttpStatus.OK);

        } catch (IOException e) {
            log.error("Erro ao gerar PDF", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Endpoint para visualizar o PDF no navegador
     * <p>
     * POST /api/orcamentos/visualizar-pdf
     */
    @PostMapping("/visualizar-pdf")
    public ResponseEntity<byte[]> visualizarPdf(@RequestBody Orcamento orcamento) {
        try {
            log.info("Visualizando PDF para orçamento: {}", orcamento.getNumeroOrdemServico());

            ByteArrayOutputStream pdfBytes = pdfGeneratorService.gerarPdfOrcamento(orcamento);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.add("Content-Disposition", "inline; filename=orcamento.pdf");

            return new ResponseEntity<>(pdfBytes.toByteArray(), headers, HttpStatus.OK);

        } catch (IOException e) {
            log.error("Erro ao visualizar PDF", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Endpoint para enviar o orçamento por email
     * <p>
     * POST /api/orcamentos/enviar-email
     *
     * @param request Dados do orçamento e email do destinatário
     * @return Status do envio
     */
    @PostMapping("/enviar-email")
    public ResponseEntity<ApiResponse> enviarPorEmail(@RequestBody EmailRequest request) {
        try {
            log.info("Enviando orçamento por email para: {}", request.getDestinatario());

            emailService.enviarOrcamentoPorEmail(
                    request.getDestinatario(),
                    request.getOrcamento()
            );

            return ResponseEntity.ok(
                    new ApiResponse(true, "Email enviado com sucesso!")
            );

        } catch (MessagingException | IOException e) {
            log.error("Erro ao enviar email", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Erro ao enviar email: " + e.getMessage()));
        }
    }

    /**
     * Endpoint para enviar para múltiplos destinatários
     * <p>
     * POST /api/orcamentos/enviar-email-multiplos
     */
    @PostMapping("/enviar-email-multiplos")
    public ResponseEntity<ApiResponse> enviarParaMultiplos(@RequestBody EmailMultiploRequest request) {
        try {
            log.info("Enviando orçamento para {} destinatários",
                    request.getDestinatarios().length);

            emailService.enviarOrcamentoParaMultiplosDestinatarios(
                    request.getDestinatarios(),
                    request.getOrcamento()
            );

            return ResponseEntity.ok(
                    new ApiResponse(true,
                            String.format("Email enviado com sucesso para %d destinatários!",
                                    request.getDestinatarios().length))
            );

        } catch (MessagingException | IOException e) {
            log.error("Erro ao enviar emails", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Erro ao enviar emails: " + e.getMessage()));
        }
    }

    /**
     * Endpoint de health check
     * <p>
     * GET /api/orcamentos/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse> healthCheck() {
        return ResponseEntity.ok(
                new ApiResponse(true, "Serviço de orçamentos está funcionando!")
        );
    }

    // Classes auxiliares para requests e responses

    /**
     * Request para envio de email individual
     */
    @lombok.Data
    public static class EmailRequest {
        private String destinatario;
        private Orcamento orcamento;
    }

    /**
     * Request para envio de email múltiplo
     */
    @lombok.Data
    public static class EmailMultiploRequest {
        private String[] destinatarios;
        private Orcamento orcamento;
    }

    /**
     * Response padrão da API
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class ApiResponse {
        private boolean sucesso;
        private String mensagem;
    }
}
