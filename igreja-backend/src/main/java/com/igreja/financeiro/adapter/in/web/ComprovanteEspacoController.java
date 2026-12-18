package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.domain.model.EspacoComprovantes;
import com.igreja.financeiro.domain.port.in.ComprovanteEspacoUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comprovantes")
public class ComprovanteEspacoController {

    private final ComprovanteEspacoUseCase useCase;

    public ComprovanteEspacoController(ComprovanteEspacoUseCase useCase) {
        this.useCase = useCase;
    }

    public record EspacoResponse(long arquivosBytes, long arquivosQuantidade,
                                 long discoTotalBytes, long discoLivreBytes, double usoPercentual) {
        static EspacoResponse from(EspacoComprovantes espaco) {
            return new EspacoResponse(espaco.arquivosBytes(), espaco.arquivosQuantidade(),
                    espaco.discoTotalBytes(), espaco.discoLivreBytes(), espaco.usoPercentual());
        }
    }

    /** Espaço ocupado pelos comprovantes e uso do disco (para o alerta do Dashboard). */
    @GetMapping("/espaco")
    public EspacoResponse espaco() {
        return EspacoResponse.from(useCase.consultar());
    }
}
