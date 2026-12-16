package de.thm.mni.boardloggd_frontend.helperScripts
import kotlin.random.Random

fun GenerateProfileText(): String {
    val randomSeed: Int = Random.nextInt(10)
    var text: String = ""

    when (randomSeed) {
        0 -> text = "Insert your cool catchphrase here!"
        1 -> text = "Beware of Alex, he is a Gauner"
        2 -> text = "We do not value your privacy!"
        3 -> text = "We hope you are having a great day!"
        4 -> text = "When life gives you lemons, just feed them to children"
        5 -> text = "Swiggity Swooty we are coming for your booty"
        6 -> text = "Life could be dream, but sadly dreams rarely come true"
        7 -> text = "But how IS a bee able to fly now??"
        8 -> text = "Do not listen to the Internet"
        9 -> text = "Have you ever met Slendermans gay cousin, iLikeMenderman?"
    }

    return text
}