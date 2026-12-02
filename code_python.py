import serial
from datetime import datetime
import time as heure
import RPi.GPIO as gpio
import requests
def setup():
    print("Setting up gpios")
    gpio.setmode(gpio.BCM)
    print("configuration en entrÃƒÂ©s et en sorties")
    global led1
    led1=3
    global led2
    led2=4
    global led3
    led3=17
    global led4
    led4=27
    global bouton1
    bouton1=22
    global bouton2
    bouton2=23
    global bouton3
    bouton3=24
    global bouton4
    bouton4=25
    gpio.setup(led1,gpio.OUT)
    gpio.setup(led2,gpio.OUT)
    gpio.setup(led3,gpio.OUT)
    gpio.setup(led4,gpio.OUT)
    gpio.setup(bouton1,gpio.IN)
    gpio.setup(bouton2,gpio.IN)
    gpio.setup(bouton3,gpio.IN)
    gpio.setup(bouton4,gpio.IN)
    gpio.output(led1,gpio.LOW)
    gpio.output(led2,gpio.LOW)
    gpio.output(led3,gpio.LOW)
    gpio.output(led4,gpio.LOW)
    global liaison_serie
    liaison_serie=serial.Serial("/dev/ttyAMA0",9600,timeout=1)
    heure.sleep(2)
    print("Liaison avec Arduino s'est etablie avec succÃƒÂ©s")
  

def appliquer_planning():
    regler_tous_automatiquement()
    regler_tous_manuellement()

def est_nuit():
    timestamp=int(time.time())
    date_object=datetime.datetime.fromtimestamp(timestamp)
    date_string=date_object.strftime("%Y-%m-%d %H:%M:%S")
    temps=date_string[date_string.find(" "):len(date_string)]
    hour=int(temps[0:temps.find(":")])
    temps=temps[temps.find(":")+1:len(temps)]
    minute=int(temps[0:temps.find(":")])
    if(heure>=18):
        return True
    else:
        if(heure<7):
            return True
        else:
            if(heure==7):
                if(minute<30):
                    return True
                else:
                    return False
            else:
                return False

def regler_tous_automatiquement():
        for id in (1, 2, 3, 4):
            print("regler la chambre "+str(id)+" automatiquement")
            piece = requests.get(f"http://localhost:2026/manip_chambre/{id}/get_recent_manip").json()
            mode_automatique=piece["ec_Auto"]
            print("mode automatique",mode_automatique)
            if(mode_automatique):#si mode automatique est activÃ©
                if(est_nuit()):
                    if(etat_capteur()):
                        regler_piece_automatiquement(piece)#allumer ou eteindre la piece pendant la nuit et par validation de capteur de presence
                #else:
                    #allumer_eteindre(piece,False)
            heure.sleep(2)

def regler_tous_manuellement():
    for id in (1,2,3,4):
        print("regler la chambre "+str(id)+" manuellement")
        piece = requests.get(f"http://localhost:2026/manip_chambre/{id}/get_recent_manip").json()
        mode_automatique=piece["ec_Auto"]
        print("mode automatique",mode_automatique)
        if(not mode_automatique):#si mode manuel est activÃ©
            if(id==1):
                    if(gpio.input(bouton1)==gpio.HIGH):
                        regler_piece_bouton(piece)#allumer ou eteindre la piece par appuis sur le bouton qui la correspond
                    else:
                        regler_piece_base(piece)#allumer ou eteindre la piece par telephone (telephone allume ou eteint la lumiere et sauvegarde dans la base pour que le programme lit les modifs
            else:        
                    if(id==2):
                            if(gpio.input(bouton2)==gpio.HIGH):
                                regler_piece_bouton(piece)
                            else:
                                regler_piece_base(piece)
                    else:
                        if(id==3):
                            if(gpio.input(bouton3)==gpio.HIGH):
                                regler_piece_bouton(piece)
                            else:
                                regler_piece_base(piece)
                        else:
                                if(id==4):
                                    if(gpio.input(bouton4)==gpio.HIGH):
                                        regler_piece_bouton(piece)
                                    else:
                                        regler_piece_base(piece)
        heure.sleep(2)
def regler_piece_automatiquement(piece):
    allumer_eteindre_capteur(piece,(not piece["allumee"])) #allumer ou eteindre par validation de capetur de presence, en recuperant l'Ã©tat de la lumiere de la chambre et en l'inversant de non allumÃ© vers allume et inverse 

def allumer_eteindre_capteur(piece,allume):
    id_chambre=piece["chambre"]["id"]#verification de l'identifiant de la chambre
    if(allume):#si on veut allumer la chambre
        if(id_chambre==1):
            gpio.output(led1,gpio.HIGH)
        else:
            if(id_chambre==2):
                gpio.output(led2,gpio.HIGH)
            else:
                if(id_chambre==3):
                    gpio.output(led3,gpio.HIGH)
                else:
                    if(id_chambre==4):
                        gpio.output(led4,gpio.HIGH)
        piece_modifie=piece
        piece_modifie["allumee"]=True
        requests.put(f"http://localhost:2026/manip_chambre/update_manip",json=piece_modifie)# sauvegarder les modifications de l'etat de la chambre dans la base de donnÃ©es
    else:
        if(not allume):#si on veut eteindre la chambre
            if(id_chambre==1):
                gpio.output(led1,gpio.LOW)
            else:
                if(id_chambre==2):
                    gpio.output(led2,gpio.LOW)
                else:
                    if(id_chambre==3):
                        gpio.output(led3,gpio.LOW)
                    else:
                        if(id_chambre==4):
                            gpio.output(led4,gpio.LOW)
            piece_modifie=piece
            piece_modifie["allumee"]=False
            requests.put(f"http://localhost:2026/manip_chambre/update_manip",json=piece_modifie)# sauvegarder les modifications de l'etat de la chambre dans la base de donnÃ©es

def regler_piece_bouton(piece):
    print("regler piece "+piece["chambre"]["nom_chambre"]+" par bouton")
    print("A partir de la base de donnÃ©es la piece "+piece["chambre"]["nom_chambre"]+" est ",piece["allumee"])
    print("Par appuis de bouton la lumiere de la piece sera ",not piece["allumee"])
    allumer_eteindre_bouton(piece,(not piece["allumee"]))#allumer et eteindre la chambre par validation de l'appuis sur le bouton poussoir et en inversant l'etat de la lumiere de la chambre recuperÃ© de la base de donÃ©es

def regler_piece_base(piece):
    print("regler piece "+piece["chambre"]["nom_chambre"]+" par base")
    print("A partir de la base de donnÃ©es la piece "+piece["chambre"]["nom_chambre"]+" est ",piece["allumee"])  
    allumer_eteindre(piece,piece["allumee"])#allumer ou eteindre la chambre en recuperant l'etat de sa lumiere 'modifiÃ© par l'app mobile ou par l'app web '

def allumer_eteindre(piece,allumee):
    id_chambre=piece["chambre"]["id"]
    if(allumee):#si la chambre est allumee
        if(id_chambre==1):
            gpio.output(led1,gpio.HIGH)
        else:
            if(id_chambre==2):
                gpio.output(led2,gpio.HIGH)
            else:
                if(id_chambre==3):
                    gpio.output(led3,gpio.HIGH)
                else:
                    if(id_chambre==4):
                        gpio.output(led4,gpio.HIGH)
    else:#sinon
        if(not allumee):#si la chambre est eteinte
            if(id_chambre==1):
                gpio.output(led1,gpio.LOW)
            else:
                if(id_chambre==2):
                    gpio.output(led2,gpio.LOW)
                else:
                    if(id_chambre==3):
                        gpio.output(led3,gpio.LOW)
                    else:
                        if(id_chambre==4):
                            gpio.output(led4,gpio.LOW)

def allumer_eteindre_bouton(piece,allume):
    id_chambre=piece["chambre"]["id"]#verification de l'identifiant de la chambre
    if(allume):#si on veut allumer la chamnbre
        if(id_chambre==1):
            gpio.output(led1,gpio.HIGH)
        else:
            if(id_chambre==2):
                gpio.output(led2,gpio.HIGH)
            else:
                if(id_chambre==3):
                    gpio.output(led3,gpio.HIGH)
                else:
                    if(id_chambre==4):
                        gpio.output(led4,gpio.HIGH)
        piece_modifie=piece
        piece_modifie["allumee"]=True
        requests.put(f"http://localhost:2026/manip_chambre/update_manip",json=piece_modifie)#sauvegarder les modifs dans la base de donnÃ©es
    else:
        if(not allume):#si on veut eteindre la lumiere de la chambre
            if(id_chambre==1):
                gpio.output(led1,gpio.LOW)
            else:
                if(id_chambre==2):
                    gpio.output(led2,gpio.LOW)
                else:
                    if(id_chambre==3):
                        gpio.output(led3,gpio.LOW)
                    else:
                        if(id_chambre==4):
                            gpio.output(led4,gpio.LOW)
            piece_modifie=piece
            piece_modifie["allumee"]=False
            requests.put(f"http://localhost:2026/manip_chambre/update_manip",json=piece_modifie)#sauvegarder les modifs dans la base de donnÃ©es

def etat_capteur():
    ok=liaison_serie.readline().decode('utf-8').rstrip()#recuperer l'etat de capteur lit par la carte Arduino UNO
    liaison_serie.reset_input_buffer()#vider l'espace de stockage des Ã©tats de capteur rÃ©cupÃ©rÃ© par liaison serie pour ne pas recuperer les Ã©tats precendents du capteur et recuperer les etats actuels
    print("chaine de la liaison serie "+ok)
    return (ok=="Il y a un mvt")
def main():#programme principal
    setup()#initialisation
    while True:
        appliquer_planning()
main()
