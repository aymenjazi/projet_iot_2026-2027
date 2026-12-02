const autoBtn = document.getElementById("autoBtn");
const manualBtn = document.getElementById("manualBtn");

const leds = [
  document.getElementById("led1"),
  document.getElementById("led2"),
  document.getElementById("led3"),
  document.getElementById("led4"),
];

// URL de ton Web Service Spring Boot
const SERVER = "http://192.168.100.160:2026";

// Mode actuel
let mode = "MANUAL";

// États des chambres
let ledStates = [false, false, false, false];

// =================================
// AJOUTER UNE MANIPULATION
// =================================

async function getChambres() {
  try {
    let reponse = await fetch(SERVER + "/chambre/get_chambers");
    let data = reponse.json();
    return data;
  } catch (error) {
    console.log(error);
    return [];
  }
}
async function addManipulation(objet, selectedMode) {
  try {
    for (let i = 0; i < objet.length; i++) {
      console.log("objet " + i.toString(), objet[i]);
      let response = await fetch(SERVER + "/manip_chambre/add_manip_chamber", {
        method: "POST",

        headers: {
          "Content-Type": "application/json",
        },

        body: JSON.stringify({
          chambre: objet[i],
          ec_Auto: selectedMode,
          allumee: false,
        }),
      });
      if (!response.ok) {
        throw new Error("Erreur ajout manipulation");
      }
      console.log("Manipulation ajoutée :", selectedMode);
    }
  } catch (error) {
    console.error(error);

    alert("Erreur de communication avec le serveur");
  }
}

// =================================
// MODE AUTOMATIQUE
// =================================

autoBtn.addEventListener("click", async () => {
  mode = "AUTO";

  autoBtn.style.opacity = "1";
  manualBtn.style.opacity = "0.65";
  let reponse = await getChambres();
  await addManipulation(reponse, true);
});

// =================================
// MODE MANUEL
// =================================

manualBtn.addEventListener("click", async () => {
  mode = "MANUAL";

  manualBtn.style.opacity = "1";
  autoBtn.style.opacity = "0.65";
  console.log("manual en cours...");
  let reponse = await getChambres();
  if (reponse) {
    console.log("ok");
    console.log(reponse);
    await addManipulation(reponse, false);
  } else {
    console.error(
      "Impossible de récupérer les chambres : la réponse est null."
    );
  }
});

// =================================
// RECUPERER LA DERNIERE MANIPULATION
// =================================

async function getRecentManip(id) {
  try {
    const response = await fetch(
      SERVER + "/manip_chambre/" + id + "/get_recent_manip"
    );

    if (!response.ok) {
      throw new Error("Manipulation introuvable");
    }

    const data = await response.json();

    console.log("Dernière manipulation :", data);

    return data;
  } catch (error) {
    console.error(error);

    alert("Impossible de récupérer la manipulation");

    return null;
  }
}

// =================================
// METTRE A JOUR LA MANIPULATION
// =================================

async function updateManipulation(objet, state) {
  objet["allumee"] = state;
  try {
    const response = await fetch(SERVER + "/manip_chambre/update_manip", {
      method: "PUT",

      headers: {
        "Content-Type": "application/json",
      },

      body: JSON.stringify(objet),
    });

    if (!response.ok) {
      throw new Error("Erreur mise à jour");
    }

    console.log("Manipulation mise à jour");
  } catch (error) {
    console.error(error);

    alert("Erreur pendant la mise à jour");
  }
}

// =================================
// CONTROL DES CHAMBRES
// =================================

leds.forEach((led, index) => {
  led.addEventListener("click", async () => {
    if (mode !== "MANUAL") {
      alert("Activez le mode MANUAL !");
      return;
    }

    const chambreId = index + 1;

    // Récupérer la dernière manipulation
    const manipulation = await getRecentManip(chambreId);

    if (!manipulation) return;

    // Changer l'état
    ledStates[index] = !ledStates[index];

    const state = ledStates[index] ? "ON" : "OFF";
    led.textContent = "chambre " + chambreId + " - " + state;

    led.classList.toggle("on", ledStates[index]);

    // Mettre à jour la manipulation
    await updateManipulation(manipulation, ledStates[index]);
  });
});
