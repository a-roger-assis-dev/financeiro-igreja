package com.igreja.financeiro.adapter.in.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Encaminha as rotas do SPA (Angular embutido em resources/static) para o index.html,
 * para que acessos diretos como /dashboard nao retornem 404 do backend.
 */
@Controller
public class SpaController {

    @GetMapping({
            "/dashboard",
            "/membros",
            "/dizimos",
            "/ofertas",
            "/despesas",
            "/patrimonio",
            "/reservas-investimentos",
            "/planejamento"
    })
    public String forward() {
        return "forward:/index.html";
    }
}
