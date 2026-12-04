package ifrn.pi.loja.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import ifrn.pi.loja.models.Configuracao;

public interface ConfiguracaoRepository extends JpaRepository<Configuracao, String> {

}
