package br.com.portoresolve.geradorpdf;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GeradorPdfApplication {

	public static void main(String[] args) {
		SpringApplication.run(GeradorPdfApplication.class, args);

		System.out.println("\n" +
				"==========================================================\n" +
				"  PortoServiço - Gerador de PDF de Orçamentos\n" +
				"==========================================================\n" +
				"  Aplicação iniciada com sucesso!\n" +
				"  \n" +
				"  Acesse: http://localhost:8080\n" +
				"  \n" +
				"  Endpoints disponíveis:\n" +
				"  - POST /api/orcamentos/gerar-pdf\n" +
				"  - POST /api/orcamentos/enviar-email\n" +
				"  - GET  /api/orcamentos/health\n" +
				"==========================================================\n"
		);
	}

}
