package laboratorio;

/**
 * @author t.bernasconi
 */
public class LAB_Fornitore
{
	private String nome = "";
	private String email = "";
	private String emailMSDS = "";
	private String codice = "";
	private String telefono = "";
	private boolean attivo = true;
	
	public String getNome()
	{
		return nome;
	}
	
	public void setNome(String nome)
	{
		this.nome = nome;
	}
	
	public String getEmail()
	{
		return email;
	}
	
	public void setEmail(String email)
	{
		this.email = email;
	}
	
	public String getEmailMSDS()
	{
		return emailMSDS;
	}
	
	public void setEmailMSDS(String emailMSDS)
	{
		this.emailMSDS = emailMSDS;
	}
	
	public String getCodice()
	{
		return codice;
	}
	
	public void setCodice(String codice)
	{
		this.codice = codice;
	}
	
	public boolean isAttivo()
	{
		return attivo;
	}
	
	public void setAttivo(boolean attivo)
	{
		this.attivo = attivo;
	}
	
	public String getTelefono()
	{
		return telefono;
	}
	
	public void setTelefono(String telefono)
	{
		this.telefono = telefono;
	}
}