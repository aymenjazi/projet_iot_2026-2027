package org.sem31.projet_iot.webServices;

import org.sem31.projet_iot.entites.utilisateurSQL;
import org.sem31.projet_iot.repository.utilisateurSQLRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Component
@Path("/utilisateur")
public class utilisateurWS {
	@Autowired
	private utilisateurSQLRepository ur;
	@Autowired 
	private PasswordEncoder passwordEncrypt;
	@POST
	@Path("/insert_user")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response insert(utilisateurSQL u) {
		u.setPassword(passwordEncrypt.encode(u.getPassword()));
		utilisateurSQL su=ur.save(u);
		if(su!=null) {
			return Response.ok("user is successfully created").build();
		}
		else {
			return Response.status(Response.Status.NO_CONTENT).build();
		}
	}
	@GET
	@Path("/get_user")
	@Produces(MediaType.APPLICATION_JSON)
	public utilisateurSQL getUser(@QueryParam(value="email")String email,@QueryParam(value="password")String password) {
		utilisateurSQL u=ur.findByEmailAndPassword(email,password);
		return u;
	}
}
