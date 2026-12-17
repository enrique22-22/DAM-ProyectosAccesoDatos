package pojos;

import java.time.LocalDateTime;
import java.util.Objects;

public class Multa {

	private Integer idMulta;
	private String login;
	private LocalDateTime fechaInicio;
	private LocalDateTime fechaFin;
	private String estadoMulta;

	public Multa() {
	}

	public Multa(Integer idMulta, String login, LocalDateTime fechaInicio,
			LocalDateTime fechaFin, String estadoMulta) {
		this.idMulta = idMulta;
		this.login = login;
		this.fechaInicio = fechaInicio;
		this.fechaFin = fechaFin;
		this.estadoMulta = estadoMulta;
	}

	public Integer getIdMulta() {
		return idMulta;
	}

	public void setIdMulta(Integer idMulta) {
		this.idMulta = idMulta;
	}

	public String getLogin() {
		return login;
	}

	public void setLogin(String login) {
		this.login = login;
	}

	public LocalDateTime getFechaInicio() {
		return fechaInicio;
	}

	public void setFechaInicio(LocalDateTime fechaInicio) {
		this.fechaInicio = fechaInicio;
	}

	public LocalDateTime getFechaFin() {
		return fechaFin;
	}

	public void setFechaFin(LocalDateTime fechaFin) {
		this.fechaFin = fechaFin;
	}

	public String getEstadoMulta() {
		return estadoMulta;
	}

	public void setEstadoMulta(String estadoMulta) {
		this.estadoMulta = estadoMulta;
	}

	@Override
	public int hashCode() {
		return Objects.hash(idMulta);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		Multa other = (Multa) obj;
		return Objects.equals(idMulta, other.idMulta);
	}

	@Override
	public String toString() {
		return "Multa [idMulta=" + idMulta + ", login=" + login + ", fechaInicio=" + fechaInicio
				+ ", fechaFin=" + fechaFin + ", estadoMulta=" + estadoMulta + "]";
	}
}
