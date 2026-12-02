#include<stdio.h>
#include<stdlib.h>
#include<wiringPi.h>
#include<time.h>
#include<string.h>
#include<wiringSerial.h>
#include<curl/curl.h>
#include<cjson/cJSON.h>
#define led1 9
#define led2 7
#define led3 0
#define led4 2
#define bouton1 3
#define bouton2 4
#define bouton3 5
#define bouton4 6
int liaison_serie;
char *hour;
char *minute;
CURL * curl;
typedef struct str{
    char * string;
    size_t size;
}str;
str * reponse;
size_t convertResponseToString(void * contents,size_t size,size_t nb_caracteres,void* s){
    size_t longueur=size*nb_caracteres;
    str* contenu= (str*)(s);
    char* reallocation=realloc(contenu->string,contenu->size+longueur+1);
    if(reallocation==NULL){
	printf("Erreur d'allocation\n");
	return 1;
    }
    contenu->string=reallocation;
    contenu->size=contenu->size+longueur+1;
    memcpy(contenu->string,contents,longueur);
    char *y=malloc(sizeof(contenu->size));
    y=contenu->string+contenu->size-1;
    *(y)='\0';
    return longueur;
}

int recuperer_chambre(int id){
    curl=curl_easy_init();
    if(curl==NULL){
	printf("Erreur de creation de connexion\n");
	return 1;
    }
    printf("Construction d'une Connexion avec succÃƒÂ©s\n");
    printf("Creation d'une chaine reponse\n");
    reponse=malloc(sizeof(str));
    reponse->string=malloc(1);
    reponse->size=0;
    *(reponse->string)='\0';
    printf("Liaison avec le serveur\n");
    printf("creation de la chaine url\n");
    char* url=malloc(strlen("http://localhost:2026/manip_chambre/")+1+strlen("/get_recent_manip"));
    printf("remplir la chaine url\n");
    strcpy(url,"http://localhost:2026/manip_chambre/");
    printf("contenu de la chaine url est %s\n",url);
    printf("creation de la chaine pour id\n");
    char *c=malloc(sizeof(char)*2);
    char *t=malloc(sizeof(char)*2);
    t=c;
    printf("conversion de l'id en caractere\n");
    *(t)=id+'0';
    t=t+1;
    printf("finission de la chaine\n");
    *(t)='\0';
    printf("concatenation de la chaine url avec l'id\n");
    strcat(url,c);
    printf("concatenation de la chaine url avec le path de la mÃƒÂ©thode\n");
    strcat(url,"/get_recent_manip");
    printf("ajout de l'url dans le service curl\n");
    printf("la chaine url est %s\n",url);
    curl_easy_setopt(curl,CURLOPT_URL,url);
    printf("traitement de donnÃƒÂ©es\n");
    curl_easy_setopt(curl,CURLOPT_WRITEFUNCTION,convertResponseToString);
    printf("ecriture des donnÃƒÂ©es sous forme d'une chaine de caracteres\n");
    curl_easy_setopt(curl,CURLOPT_WRITEDATA,(void*)reponse);
    printf("Execution en cours\n");
    CURLcode res=curl_easy_perform(curl);
    printf("Fin d'execution\n");
    if(res!=CURLE_OK){
	printf("Erreur de recuperation de mode d'eclairage des chambres\n");
	curl_easy_cleanup(curl);
	return 1;
    }
    printf("Le contenu de la chaine reponse est '%s'\n",reponse->string);
    curl_easy_cleanup(curl);
    return 0;
}

void allumer_chambre_par_base(int id){
    printf("allumer chambre_ %d par base\n",id);
    if(id==1){
	digitalWrite(led1,HIGH);
    }
    else{
        if(id==2){
            digitalWrite(led2,HIGH);
        }
	else{
            if(id==3){
                digitalWrite(led3,HIGH);
            }
	    else{
                if(id==4){
                    digitalWrite(led4,HIGH);
		}
            }
	}
    }
}

int update_etat_lumiere_chambre(cJSON *objet,bool ok){
    reponse=malloc(sizeof(str));
    reponse->string=malloc(sizeof(char));
    reponse->size=0;
    *(reponse->string)='\0';
    cJSON *allumee = cJSON_CreateBool(ok);
    cJSON_ReplaceItemInObjectCaseSensitive(objet, "allumee", allumee);
    char *json_string = cJSON_PrintUnformatted(objet);
    printf("JSON construit : %s\n", json_string);
    char * url=malloc(strlen("http://localhost:2026/manip_chambre/update_manip")+1);
    strcpy(url,"http://localhost:2026/manip_chambre/update_manip");
    curl=curl_easy_init();
    curl_easy_setopt(curl,CURLOPT_URL,url);
    struct curl_slist *headers = NULL;
    headers = curl_slist_append(headers, "Content-Type: application/json");
    curl_easy_setopt(curl, CURLOPT_HTTPHEADER, headers);
    curl_easy_setopt(curl, CURLOPT_CUSTOMREQUEST, "PUT");
    curl_easy_setopt(curl, CURLOPT_POSTFIELDS, json_string);
    printf("traitement de donnÃƒÂ©es\n");
    curl_easy_setopt(curl,CURLOPT_WRITEFUNCTION,convertResponseToString);
    printf("ecriture des donnÃƒÂ©es sous forme d'une chaine de caracteres\n");
    curl_easy_setopt(curl,CURLOPT_WRITEDATA,(void*)reponse);
    printf("Execution en cours\n");
    CURLcode res=curl_easy_perform(curl);
    printf("Fin d'execution\n");
    if(res!=CURLE_OK){
        printf("Erreur de recuperation de mode d'eclairage des chambres\n");
        curl_easy_cleanup(curl);
        return 1;
    }

    printf("Le contenu de la chaine reponse est '%s'\n",reponse->string);
    curl_easy_cleanup(curl);
    free(reponse);
    return 0;
}
int allumer_chambre_manuellement_par_bouton(cJSON * objet){
    cJSON *item_chambre=cJSON_GetObjectItemCaseSensitive(objet,"chambre");
    //cJSON *item_nom=cJSON_GetObjectItemCaseSensitive(item_chambre,"nom_chambre");
    cJSON *item_id = cJSON_GetObjectItemCaseSensitive(item_chambre, "id");
    int id=item_id->valueint;
    printf("%d\n",id);
    if(id==1){
		printf("%d\n",digitalRead(bouton1)==HIGH);
	if(digitalRead(bouton1)==HIGH){
	    printf("bouton 1 est cliquÃ©\n");
	    if(update_etat_lumiere_chambre(objet,true)==1){
		return 1;
	    }

	    digitalWrite(led1,HIGH);
	}
    }
    else{
        if(id==2){
            if(digitalRead(bouton2)==HIGH){
		printf("bouton 2 est cliquÃ©\n");
		if(update_etat_lumiere_chambre(objet,true)==1){
		    return 1;
		}
                digitalWrite(led2,HIGH);
	    }
        }
	else{
            if(id==3){
                if(digitalRead(bouton3)==HIGH){
		    printf("bouton 3 est cliquÃ©\n");
		    if(update_etat_lumiere_chambre(objet,true)==1){
			return 1;
		    }
		    digitalWrite(led3,HIGH);
		}
            }
            else{
                if(id==4){
                    if(digitalRead(bouton4)==HIGH){
			printf("bouton 4 est cliquÃ©");
			if(update_etat_lumiere_chambre(objet,true)==1){
			    return 1;
			}
                        digitalWrite(led4,HIGH);
		    }
                }
            }
	}
    }	
    return 0;
}

void allumer_chambre_manuellement(int id){
    printf("allumer la chambre %d manuellement\n",id);
    if(recuperer_chambre(id)==1){
	return ;
    }
    printf("contenu de la chaine reponse est '%s'\n",reponse->string);
    if(strcmp(reponse->string,"")==0){
	free(reponse);
	printf("chaine vide\n");
	return ;
    }
    cJSON * objet=cJSON_Parse(reponse->string);
    free(reponse);
    cJSON * automatique=cJSON_GetObjectItemCaseSensitive(objet,"ec_Auto");
    bool eclairage_automatique=cJSON_IsTrue(automatique);
    if(!eclairage_automatique){
	cJSON * allumee=cJSON_GetObjectItemCaseSensitive(objet,"allumee");
    	bool isAllumee=cJSON_IsTrue(allumee);
        if(!isAllumee){
	    printf("lol\n");
	    if(allumer_chambre_manuellement_par_bouton(objet)==1){
		printf("wakeup\n");
		return ;
	    }
	}
        else{
	    printf("lol2\n");
	    allumer_chambre_par_base(id);
	}
    }
}

int eteindre_chambre_par_bouton(cJSON *objet){
    cJSON *item_chambre=cJSON_GetObjectItemCaseSensitive(objet,"chambre");
    cJSON *item_id = cJSON_GetObjectItemCaseSensitive(item_chambre, "id");
    int id=item_id->valueint;
    if(id==1){
        if(digitalRead(bouton1)==HIGH){
	    if(update_etat_lumiere_chambre(objet,false)==1){
            	return 1;
	    }
	    digitalWrite(led1,LOW);
	}
    }
    else{
	if(id==2){
	    if(digitalRead(bouton2)==HIGH){
		if(update_etat_lumiere_chambre(objet,false)==1){
		    return 1;
		}
		digitalWrite(led2,LOW);
	    }
        }
        else{
            if(id==3){
                if(digitalRead(bouton3)==HIGH){
		    if(update_etat_lumiere_chambre(objet,false)==1){
			return 1;
		    }
                    digitalWrite(led3,LOW);
		}
            }
            else{
                if(id==4){
                    if(digitalRead(bouton4)==HIGH){
			if(update_etat_lumiere_chambre(objet,false)==1){
			    return 1;
			}
                        digitalWrite(led4,LOW);
		    }
                }
            }
	}
    }
    return 0;
}

void eteindre_chambre_par_base(int id){
    if(id==1){
	digitalWrite(led1,LOW);
    }
    else{
        if(id==2){
            digitalWrite(led2,LOW);
	}
        else{
            if(id==3){
		digitalWrite(led3,LOW);
	    }
            else{
                if(id==4){
                    digitalWrite(led4,LOW);
		}
            }
        }
    }
}

void eteindre_chambre_manuellement(int id){
    printf("ÃƒÂ©teindre la chambre %d manuellement\n",id);
    if(recuperer_chambre(id)==1){
	return ;
    }
    if(strcmp(reponse->string,"")==0){
	free(reponse);
	return ;
    }
    cJSON * objet=cJSON_Parse(reponse->string);
    free(reponse);
    cJSON * automatique=cJSON_GetObjectItemCaseSensitive(objet,"ec_Auto");
    bool eclairage_automatique=cJSON_IsTrue(automatique);
    if(!eclairage_automatique){
        cJSON * allumee=cJSON_GetObjectItemCaseSensitive(objet,"allumee");
        bool isAllumee=cJSON_IsTrue(allumee);
        if(isAllumee){
	    if(eteindre_chambre_par_bouton(objet)==1){
		return ;
	    }
	}
	else{
	    eteindre_chambre_par_base(id);
        }
    }
}

void hour_minute_retrieve(){
    time_t timestamp;
    time(&timestamp);
    char* chaine=ctime(&timestamp);
    printf("Contenu de la chaine est '%s'\n",chaine);
    chaine=strpbrk(chaine,"0123456789");
    printf("contenu de la chaine est '%s'\n",chaine);
    chaine=strchr(chaine,' ')+1;
    printf("contenu de la chaine est '%s'\n",chaine);
    hour=malloc(strcspn(chaine,":")+1);
    strncpy(hour,chaine,strcspn(chaine,":"));
    char * h=malloc(sizeof(char));
    h=hour;
    h=h+strcspn(chaine,":");
    *(h)='\0';
    printf("contenu de la chaine hour est '%s'\n",hour);
    chaine=strchr(chaine,':')+1;
    minute=malloc(strlen(chaine)+1);
    strncpy(minute,chaine,strcspn(chaine,":"));
    h=minute;
    h=h+strcspn(chaine,":");
    *(h)='\0';
    printf("contenu de la chaine minute est '%s'\n",minute);
}

char * serialDataRetrieve(){
    char * mvt=malloc(strlen("Il n' y a pas de mvt")+1);
    printf("etape 1\n");
    char *u=malloc(strlen("Il n' y a pas de mvt")+1);
    printf("etape 2\n");
    u=mvt;
    printf("etape 3\n");
    bool test=true;
    while(serialDataAvail(liaison_serie)>0 && test){
		printf("string is in the making\n");
		char c=serialGetchar(liaison_serie);
		if(c!='\n' && c!='\r'){
			*(u)=c;
			u=u+1;
		}
		else{
			if(c=='\n'){
				test=false;
			}
		}
    }
    *(u)='\0';
    printf("serial= %s\n",mvt);
    return mvt;

}

void allumer_chambre_automatiquement(int id){
    printf("Allumer la chambre %d automatiquement\n",id);
    if(recuperer_chambre(id)==1){
	return ;
    }
    cJSON * objet=cJSON_Parse(reponse->string);
    free(reponse);
    cJSON * automatique=cJSON_GetObjectItemCaseSensitive(objet,"ec_Auto");
    bool eclairage_automatique=cJSON_IsTrue(automatique);
    if(eclairage_automatique){
	hour_minute_retrieve();
	printf("done retrievement\n");
        if(strcmp(hour,"18")>=0){
			printf("mn\n");
            if(strcmp(serialDataRetrieve(),"Il y a un mvt")==0){
				printf("mmmmm\n");
				if(update_etat_lumiere_chambre(objet,true)==1){
					return ;
				}
                allumer_chambre_par_base(id);
            }
        }
        else{
	    if(strcmp(hour,"07")<0){
		if(strcmp(serialDataRetrieve(),"Il y a un mvt")==0){
		    if(update_etat_lumiere_chambre(objet,true)==1){
			return ;
		    }
		    allumer_chambre_par_base(id);
                }
	    }
            else{
		if(strcmp(hour,"07")==0){
		    if(strcmp(minute,"30")<0){
                        if(strcmp(serialDataRetrieve(),"Il y a un mvt")==0){
			    if(update_etat_lumiere_chambre(objet,true)==1){
				return ;
			    }
			    allumer_chambre_par_base(id);
                        }
                    }
                }
            }
        }
    }
    free(hour);
    free(minute);
}

void eteindre_chambre_automatiquement(int id){
    printf("ÃƒÂ©teindre la chambre %d automatiquement\n",id);
    if(recuperer_chambre(id)==1){
	return ;
    }
    printf("Le contenu de la chaine reponse est '%s'\n",reponse->string);
    cJSON * objet=cJSON_Parse(reponse->string);
    free(reponse);
    cJSON * automatique=cJSON_GetObjectItemCaseSensitive(objet,"ec_Auto");
    bool eclairage_automatique=cJSON_IsTrue(automatique);
    if(eclairage_automatique){
	hour_minute_retrieve();
	if(strcmp(hour,"18")>=0){
		printf(">18\n");
	    if(strcmp(serialDataRetrieve(),"Il y a un mvt")==0){
		if(update_etat_lumiere_chambre(objet,false)==1){
		    return ;
		}
		eteindre_chambre_par_base(id);
	    }
	}
	else{
	    if(strcmp(hour,"07")<0){
		if(strcmp(serialDataRetrieve(),"Il y a un mvt")==0){
		    if(update_etat_lumiere_chambre(objet,false)==1){
			return ;
		    }
                   eteindre_chambre_par_base(id);
                }
	    }
	    else{
		if(strcmp(hour,"07")==0){
		    /*if(strcmp(serialDataRetrieve(),"Il y a un mvt")==0){
			if(update_etat_lumiere_chambre(objet,false)==1){
                            return ;
			}
                        eteindre_chambre_par_base(id);
                    }*/
		    if(strcmp(minute,"30")<0){
			if(strcmp(serialDataRetrieve(),"Il y a un mvt")==0){
                            if(update_etat_lumiere_chambre(objet,false)==1){
                            	return ;
			    }
                            eteindre_chambre_par_base(id);
			}
		    }
		    else{
                        if(strcmp(minute,"30")>=0){
			    if(update_etat_lumiere_chambre(objet,false)==1){
                                return ;
			    }
                            eteindre_chambre_par_base(id);
                        }
                    }
		}
               else{
                    if(strcmp(hour,"07")>0 && strcmp(hour,"18")<0){
			if(update_etat_lumiere_chambre(objet,false)==1){
                            return ;
			}
			eteindre_chambre_par_base(id);
                    }
                }
            }
    	}
    }
}

int setup(){
    printf("seeting up wiring pi\n");
    wiringPiSetup();
    printf("pinmode...\n");
    pinMode(led1,OUTPUT);
    pinMode(led2,OUTPUT);
    pinMode(led3,OUTPUT);
    pinMode(led4,OUTPUT);
    pinMode(bouton1,INPUT);
    pinMode(bouton2,INPUT);
    pinMode(bouton3,INPUT);
    pinMode(bouton4,INPUT);
    printf("setting up serial...\n");
    liaison_serie=serialOpen("/dev/ttyAMA0",9600);
    delay(2000);
    if(liaison_serie<0){
        printf("liaison serie='%d'\n",liaison_serie);
        printf("La liaison serie n'est pas etablie\n");
    	return 1;
    }
    return 0;
}

void loop(){
    allumer_chambre_manuellement(1);
    delay(2000);
    allumer_chambre_manuellement(2);
    delay(2000);
    allumer_chambre_manuellement(3);
    delay(2000);
    allumer_chambre_manuellement(4);
    delay(2000);
    allumer_chambre_automatiquement(1);
    delay(2000);
    allumer_chambre_automatiquement(2);
    delay(2000);
    allumer_chambre_automatiquement(3);
    delay(2000);
    allumer_chambre_automatiquement(4);
    delay(2000);
    eteindre_chambre_manuellement(1);
    delay(2000);
    eteindre_chambre_manuellement(2);
    delay(2000);
    eteindre_chambre_manuellement(3);
    delay(2000);
    eteindre_chambre_manuellement(4);
    delay(2000);
    eteindre_chambre_automatiquement(1);
    delay(2000);
    eteindre_chambre_automatiquement(2);
    delay(2000);
    eteindre_chambre_automatiquement(3);
    delay(2000);
    eteindre_chambre_automatiquement(4);
    delay(2000);
}

int main(){
    if(setup()==1){
	return 1;
    }
    while(1){
	loop();
    }
    return 0;
}