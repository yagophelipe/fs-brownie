package ifrn.pi.loja.servicos;

/**
 * Apoio para telefones brasileiros.
 */
public final class Telefones {

	private Telefones() {
	}

	/**
	 * Transforma o telefone digitado ("(84) 99911-1144") no formato que o WhatsApp usa
	 * (so numeros, com o codigo do pais: 5584999111144). Devolve null se o numero nao parecer valido.
	 */
	public static String paraWhatsapp(String telefone) {
		if (telefone == null) {
			return null;
		}

		String digitos = telefone.replaceAll("\\D", "");

		if (digitos.startsWith("00")) { // 0055 84 ...
			digitos = digitos.substring(2);
		}

		// ja vem com o 55 do Brasil: 55 + DDD + 8 ou 9 digitos
		if ((digitos.length() == 12 || digitos.length() == 13) && digitos.startsWith("55")) {
			return digitos;
		}

		// DDD + 8 ou 9 digitos
		if (digitos.length() == 10 || digitos.length() == 11) {
			return "55" + digitos;
		}

		return null;
	}

}
