package org.escolar.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.escolar.model.ConversaWhatsAppRecente;

@Stateless
public class ConversaWhatsAppRecenteService {

	@PersistenceContext
	private EntityManager em;

	/** Conversas ativas do WhatsApp (Favo), mais recente primeiro. Mantidas
	 *  pela rotina automática do Escolar (atualiza a cada 15min, tira as com
	 *  +24h sem mensagem). */
	public List<ConversaWhatsAppRecente> findAll() {
		return em.createQuery(
				"SELECT c FROM ConversaWhatsAppRecente c ORDER BY c.momento DESC",
				ConversaWhatsAppRecente.class)
				.getResultList();
	}

	/**
	 * Substitui todo o conteúdo da tabela pela lista atual de conversas
	 * ativas, preservando o "resolvido" de quem já tinha e não recebeu
	 * mensagem nova desde então (se chegou mensagem nova, volta a aparecer).
	 */
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public void substituirTodas(List<ConversaWhatsAppRecente> novas) {
		Map<String, ConversaWhatsAppRecente> existentes = new HashMap<String, ConversaWhatsAppRecente>();
		for (ConversaWhatsAppRecente c : em.createQuery("SELECT c FROM ConversaWhatsAppRecente c", ConversaWhatsAppRecente.class).getResultList()) {
			existentes.put(c.getTelefone(), c);
		}

		em.createQuery("DELETE FROM ConversaWhatsAppRecente").executeUpdate();
		// sem o flush/clear, o persistence context fica dessincronizado do
		// delete em massa (JPQL bulk delete não atualiza o contexto) e o
		// persist/merge seguinte não reinsere direito
		em.flush();
		em.clear();

		for (ConversaWhatsAppRecente c : novas) {
			ConversaWhatsAppRecente anterior = existentes.get(c.getTelefone());
			if (anterior != null && anterior.isResolvido()
					&& anterior.getMomento() != null && c.getMomento() != null
					&& !c.getMomento().after(anterior.getMomento())) {
				c.setResolvido(true);
			}
			em.persist(c);
		}
		em.flush();
		long total = (Long) em.createQuery("SELECT COUNT(c) FROM ConversaWhatsAppRecente c").getSingleResult();
		System.out.println("substituirTodas: " + novas.size() + " recebidas, " + total + " confirmadas na tabela apos flush.");
	}

	/** Marca/desmarca uma conversa como resolvida. */
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public void marcarResolvido(String telefone, boolean resolvido) {
		ConversaWhatsAppRecente c = em.find(ConversaWhatsAppRecente.class, telefone);
		if (c != null) {
			c.setResolvido(resolvido);
		}
	}
}
