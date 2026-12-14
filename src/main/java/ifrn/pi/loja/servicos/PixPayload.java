package ifrn.pi.loja.servicos;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;

public final class PixPayload {
	private PixPayload() {
	}

	public static String copiaECola(String chave, String recebedor, String cidade, BigDecimal valor) {
		if (chave == null || chave.isBlank()) {
			return null;
		}

		String contaPix = campo("00", "br.gov.bcb.pix") + campo("01", chave.trim());

		StringBuilder codigo = new StringBuilder();
		codigo.append(campo("00", "01"));
		codigo.append(campo("26", contaPix));
		codigo.append(campo("52", "0000"));
		codigo.append(campo("53", "986"));
		if (valor != null && valor.signum() > 0) {
			codigo.append(campo("54", valor.setScale(2, RoundingMode.HALF_UP).toPlainString()));
		}
		codigo.append(campo("58", "BR"));
		codigo.append(campo("59", limpar(recebedor, 25, "RECEBEDOR")));
		codigo.append(campo("60", limpar(cidade, 15, "BRASIL")));
		codigo.append(campo("62", campo("05", "***")));
		codigo.append("6304");
		codigo.append(crc16(codigo.toString()));

		return codigo.toString();
	}

	static String campo(String id, String valor) {
		return id + String.format("%02d", valor.length()) + valor;
	}

	static String limpar(String texto, int maximo, String padrao) {
		String base = texto == null ? "" : Normalizer.normalize(texto, Normalizer.Form.NFD);
		base = base.replaceAll("\\p{M}", "").replaceAll("[^A-Za-z0-9 ]", "").trim();
		if (base.isEmpty()) {
			base = padrao;
		}
		return base.length() > maximo ? base.substring(0, maximo).trim() : base;
	}

	static String crc16(String dados) {
		int crc = 0xFFFF;
		for (byte b : dados.getBytes(StandardCharsets.US_ASCII)) {
			crc ^= (b & 0xFF) << 8;
			for (int i = 0; i < 8; i++) {
				crc = (crc & 0x8000) != 0 ? ((crc << 1) ^ 0x1021) & 0xFFFF : (crc << 1) & 0xFFFF;
			}
		}
		return String.format("%04X", crc);
	}

}
