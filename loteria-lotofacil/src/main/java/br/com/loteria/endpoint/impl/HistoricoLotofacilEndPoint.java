package br.com.loteria.endpoint.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

import br.com.loteria.enums.HttpErrorStatusEnum;
import br.com.loteria.exception.LoteriaException;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HistoricoLotofacilEndPoint {
    public record Dezena(Byte dezena) {}
    public record Premio(Integer faixa, BigDecimal valorPremio) {}
    public record Resumo(Short numero, List<Dezena> dezenasLotofacil, List<Premio> listaRateioPremio) {}

    private final EntityManager em;

    public HistoricoLotofacilEndPoint(EntityManager em) {
        this.em = em;
    }

    @GetMapping("/api/sorteio-lotofacil/historico")
    @Transactional(readOnly = true)
    public List<Resumo> consultar(@RequestParam short inicio, @RequestParam short fim) {
        if (inicio < 1 || fim < inicio || fim - inicio >= 100) {
            throw new LoteriaException("Informe uma faixa de 1 a 100 concursos.", HttpErrorStatusEnum.BAD_REQUEST);
        }
        var resultados = new TreeMap<Short, Resumo>();
        em.createQuery("""
                select s.numero, d.dezena from DezenaSorteioLotofacil d join d.sorteioLotofacil s
                where s.numero between :inicio and :fim order by s.numero, d.ordem, d.dezena
                """, Object[].class).setParameter("inicio", inicio).setParameter("fim", fim)
                .getResultList().forEach(row -> resultados.computeIfAbsent((Short) row[0],
                        n -> new Resumo(n, new ArrayList<>(), new ArrayList<>()))
                        .dezenasLotofacil().add(new Dezena((Byte) row[1])));
        em.createQuery("""
                select c.numero, p.faixa, p.valorPremio from ListaRateioPremioLotofacil p
                join p.concursoLotofacil c where c.numero between :inicio and :fim order by c.numero, p.faixa
                """, Object[].class).setParameter("inicio", inicio).setParameter("fim", fim)
                .getResultList().forEach(row -> {
                    Resumo resumo = resultados.get((Short) row[0]);
                    if (resumo != null) resumo.listaRateioPremio().add(new Premio((Integer) row[1], (BigDecimal) row[2]));
                });
        return List.copyOf(resultados.values());
    }
}
