package org.escolar.service;

import java.util.List;

import javax.ejb.Stateless;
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
}
