package org.escolar.model;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * Cache das conversas ativas do WhatsApp (Wati) da Favo, escrito pela rotina
 * automática do Escolar (org.escola.rotina.AtualizadorConversasWhatsAppFavo,
 * a cada 15min). So existem aqui conversas com ultima mensagem de menos de
 * 24h - mais velho que isso a rotina nao escreve/mantem.
 */
@Entity
@Table(name = "conversa_whatsapp_recente")
public class ConversaWhatsAppRecente {

	@Id
	@Column(name = "telefone", length = 30)
	private String telefone;

	@Column(name = "nome_contato")
	private String nomeContato;

	@Column(name = "texto", length = 2000)
	private String texto;

	@Column(name = "momento")
	private Date momento;

	@Column(name = "nao_lida")
	private boolean naoLida;

	@Column(name = "atualizado_em")
	private Date atualizadoEm;

	/** Marcado manualmente pelo usuário - some da lista até chegar mensagem
	 *  nova (momento mais recente que o que estava quando foi resolvido). */
	@Column(name = "resolvido")
	private boolean resolvido;

	public String getTelefone() {
		return telefone;
	}

	public void setTelefone(String telefone) {
		this.telefone = telefone;
	}

	public String getNomeContato() {
		return nomeContato;
	}

	public void setNomeContato(String nomeContato) {
		this.nomeContato = nomeContato;
	}

	public String getTexto() {
		return texto;
	}

	public void setTexto(String texto) {
		this.texto = texto;
	}

	public Date getMomento() {
		return momento;
	}

	public void setMomento(Date momento) {
		this.momento = momento;
	}

	public boolean isNaoLida() {
		return naoLida;
	}

	public void setNaoLida(boolean naoLida) {
		this.naoLida = naoLida;
	}

	public Date getAtualizadoEm() {
		return atualizadoEm;
	}

	public void setAtualizadoEm(Date atualizadoEm) {
		this.atualizadoEm = atualizadoEm;
	}

	public boolean isResolvido() {
		return resolvido;
	}

	public void setResolvido(boolean resolvido) {
		this.resolvido = resolvido;
	}
}
