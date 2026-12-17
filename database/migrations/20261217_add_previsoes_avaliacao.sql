-- Aplicar uma vez antes da publicação. As execuções anteriores permanecem válidas.
ALTER TABLE IA_EXECUCAO_AVALIACAO_LOTOFACIL
    ADD COLUMN PREVISOES_JSON LONGTEXT NULL;
