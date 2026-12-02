//#define led 9
#define trig 8
#define echo 7
//#define capteur_mvt 9
void manipulationCapteurUltrason(){
  digitalWrite(trig,LOW);
  digitalWrite(trig,HIGH);
  delayMicroseconds(10);
  digitalWrite(trig,LOW);
  long temps=pulseIn(echo,HIGH);
  long distance=(temps*0.034)/2;
  //Serial.print("Distance mesurée est ");
  if(distance<12)
    Serial.println("Il y a un mvt");
  else
    Serial.println("Il n' y a pas de mvt");
}
/*void manipulationCapteurMvt(){
  int value=digitalRead(capteur_mvt);
  Serial.println("Il y a un mvt");
}*/
void setup() {
  pinMode(trig,OUTPUT);
  pinMode(echo,INPUT);
  //pinMode(capteur_mvt,INPUT);
  Serial.begin(9600);
  while(!Serial){
  }
  //Serial.println("Serial is ready for use");
}

void loop() {
  manipulationCapteurUltrason();
  //manipulationCapteurMvt();
  delay(2000);
  
}
