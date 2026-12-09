package org.escolar.service;

import java.util.List;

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
	 *  pelo Gerenciador (atualiza a cada 15min, tira as com +24h sem mensagem). */
	public List<ConversaWhatsAppRecente> findAll() {
		return em.createQuery(
				"SELECT c FROM ConversaWhatsAppRecente c ORDER BY c.momento DESC",
				ConversaWhatsAppRecente.class)
				.getResultList();
	}

	/** Substitui todo o conteúdo da tabela pela lista atual de conversas ativas. */
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public void substituirTodas(List<ConversaWhatsAppRecente> novas) {
		em.createQuery("DELETE FROM ConversaWhatsAppRecente").executeUpdate();
		// sem o flush/clear, o persistence context fica dessincronizado do
		// delete em massa (JPQL bulk delete não atualiza o contexto) e o
		// persist/merge seguinte não reinsere direito
		em.flush();
		em.clear();
		for (ConversaWhatsAppRecente c : novas) {
			em.persist(c);
		}
		em.flush();
		long total = (Long) em.createQuery("SELECT COUNT(c) FROM ConversaWhatsAppRecente c").getSingleResult();
		System.out.println("substituirTodas: " + novas.size() + " recebidas, " + total + " confirmadas na tabela apos flush.");
	}
}
