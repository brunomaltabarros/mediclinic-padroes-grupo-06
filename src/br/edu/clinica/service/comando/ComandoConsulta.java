package br.edu.clinica.service.comando;

public interface ComandoConsulta {
    void executar();
    void desfazer();
    String getDescricao();
}