package org.sem31.projet_iot.webServices;

import java.util.List;
import java.util.Optional;

import org.sem31.projet_iot.entites.manipulation_chambre_SQL;
import org.sem31.projet_iot.repository.manipulation_chambre_sql_repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Component
@Path("/manip_chambre")
public class manipulation_chambre_sql_WS {
	@Autowired
	manipulation_chambre_sql_repository manipchrepo;
	@POST
	@Path("/add_manip_chamber")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response insert(manipulation_chambre_SQL ch) {
		manipulation_chambre_SQL s=manipchrepo.save(ch);
		if(s==null)
			return Response.status(Response.Status.NOT_ACCEPTABLE).build();
		return Response.ok("chamber_"+s.getId()+" is successflly created").build();
	}
	@GET
	@Path("/lister_manips")
	public Response getManips() {
		List<manipulation_chambre_SQL> liste=manipchrepo.findAll();
		if(liste==null)
			return Response.status(Response.Status.CONFLICT).build();
		return Response.ok(liste).build();
	}
	@GET
	@Path("/{id}/get_recent_manip")
	public Response getLastManip(@PathParam("id")int id) {
		manipulation_chambre_SQL manip=manipchrepo.findTopByChambreIdOrderByCreatedAtDesc(id);
		if(manip==null) {
			return Response.status(Response.Status.NO_CONTENT).build();
		}
		return Response.ok(manip).build();
	}
	@PUT
	@Path("/update_manip")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response updateManip(manipulation_chambre_SQL manip) {
	    Optional<manipulation_chambre_SQL> optional =
	            manipchrepo.findById(manip.getId());
	        if (!optional.isPresent()) {
	            return Response.status(Response.Status.NOT_FOUND).build();
	        }
	        manipulation_chambre_SQL existing = optional.get();
	        existing.setAllumee(manip.isAllumee());
	        manipulation_chambre_SQL m=manipchrepo.save(existing);
		if(m==null) 
			return Response.status(Response.Status.NOT_ACCEPTABLE).build();
		return Response.ok("manip is successfully updated").build();
	}
}
