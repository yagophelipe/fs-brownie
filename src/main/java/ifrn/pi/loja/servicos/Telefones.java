package ifrn.pi.loja.servicos;

public final class Telefones {
	private Telefones() {
	}

	public static String paraWhatsapp(String telefone) {
		if (telefone == null) {
			return null;
		}

		String digitos = telefone.replaceAll("\\D", "");

		if (digitos.startsWith("00")) {
			digitos = digitos.substring(2);
		}

		if ((digitos.length() == 12 || digitos.length() == 13) && digitos.startsWith("55")) {
			return digitos;
		}

		if (digitos.length() == 10 || digitos.length() == 11) {
			return "55" + digitos;
		}

		return null;
	}

}
