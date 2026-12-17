package pojos;

import java.time.LocalDateTime;
import java.util.Objects;

public class Operacion {

	private Integer idOperacion;
	private String login;
	private String codigo;
	private String tipoOperacion;
	private String estadoOperacion;
	private LocalDateTime fechaInicio;
	private LocalDateTime fechaFin;
	private LocalDateTime fechaFinReal;

	public Operacion() {
	}

	public Operacion(Integer idOperacion, String login, String codigo, String tipoOperacion,
			String estadoOperacion, LocalDateTime fechaInicio, LocalDateTime fechaFin,
			LocalDateTime fechaFinReal) {
		this.idOperacion = idOperacion;
		this.login = login;
		this.codigo = codigo;
		this.tipoOperacion = tipoOperacion;
		this.estadoOperacion = estadoOperacion;
		this.fechaInicio = fechaInicio;
		this.fechaFin = fechaFin;
		this.fechaFinReal = fechaFinReal;
	}

	public Integer getIdOperacion() {
		return idOperacion;
	}

	public void setIdOperacion(Integer idOperacion) {
		this.idOperacion = idOperacion;
	}

	public String getLogin() {
		return login;
	}

	public void setLogin(String login) {
		this.login = login;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getTipoOperacion() {
		return tipoOperacion;
	}

	public void setTipoOperacion(String tipoOperacion) {
		this.tipoOperacion = tipoOperacion;
	}

	public String getEstadoOperacion() {
		return estadoOperacion;
	}

	public void setEstadoOperacion(String estadoOperacion) {
		this.estadoOperacion = estadoOperacion;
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

	public LocalDateTime getFechaFinReal() {
		return fechaFinReal;
	}

	public void setFechaFinReal(LocalDateTime fechaFinReal) {
		this.fechaFinReal = fechaFinReal;
	}

	@Override
	public int hashCode() {
		return Objects.hash(idOperacion);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		Operacion other = (Operacion) obj;
		return Objects.equals(idOperacion, other.idOperacion);
	}

	@Override
	public String toString() {
		return "Operacion [idOperacion=" + idOperacion + ", login=" + login + ", codigo=" + codigo
				+ ", tipoOperacion=" + tipoOperacion + ", estadoOperacion=" + estadoOperacion
				+ ", fechaInicio=" + fechaInicio + ", fechaFin=" + fechaFin
				+ ", fechaFinReal=" + fechaFinReal + "]";
	}
}