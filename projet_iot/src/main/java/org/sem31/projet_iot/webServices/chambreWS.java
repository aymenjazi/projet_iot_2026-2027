package org.sem31.projet_iot.webServices;

import java.util.Optional;

import org.sem31.projet_iot.entites.chambreSQL;
import org.sem31.projet_iot.repository.chambreSQLRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Component
@Path("/chambre")	
public class chambreWS {
	@Autowired
	chambreSQLRepository chsqlrep;
	@GET
	@Path("/get_chambers")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getChambers(){
		if(chsqlrep.findAll()==null) {
			return Response.status(Response.Status.NOT_FOUND).build();
		}
		return Response.ok(chsqlrep.findAll()).build();
	}
	@GET
	@Path("/{id}/get_chamber")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getChamber(@PathParam("id") int id) {
		Optional<chambreSQL>c=chsqlrep.findById(id);
		chambreSQL ch=c.get();
		if(ch==null) {
			return Response.status(Response.Status.NOT_FOUND).build();
		}
		return Response.ok(ch).build() ;
	}
	@POST
	@Path("/ajouter_chambre")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response allumer(chambreSQL ch) {
		chambreSQL c=chsqlrep.save(ch);
		if(c!=null) 
				return Response.ok("chamber_"+c.getId()+" is successfully added").build();
		else {
			return Response.status(Response.Status.NOT_ACCEPTABLE).build();
		}
	}
}
