package pl.gotowi.ui.onboarding

import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.getSystemResourceEnvironment
import pl.gotowi.resources.Res
import pl.gotowi.resources.demo_contact_ewa
import pl.gotowi.resources.demo_contact_jan
import pl.gotowi.resources.demo_household
import pl.gotowi.resources.demo_pet_species
import pl.gotowi.resources.demo_place_closet
import pl.gotowi.resources.demo_place_closet_detail
import pl.gotowi.resources.demo_place_cottage
import pl.gotowi.resources.demo_place_cottage_detail
import pl.gotowi.resources.demo_place_gate
import pl.gotowi.resources.demo_place_gate_detail
import pl.gotowi.resources.demo_place_shelter
import pl.gotowi.resources.demo_place_shelter_detail
import pl.gotowi.resources.demo_place_square
import pl.gotowi.resources.demo_place_square_detail
import pl.gotowi.resources.demo_supply_food
import pl.gotowi.resources.demo_supply_torch
import pl.gotowi.resources.demo_supply_water
import pl.gotowi.ui.applyResourceLanguage
import pl.gotowi.ui.currentUiLanguage

suspend fun localizedDemoText(language: String?): DemoText {
    // A switch can re-seed the demo before Compose has recomposed with the new locale.
    if (language != null && language != currentUiLanguage()) applyResourceLanguage(language)
    val environment = getSystemResourceEnvironment()
    return DemoText(
        household = getString(environment, Res.string.demo_household),
        gate = getString(environment, Res.string.demo_place_gate),
        gateDetail = getString(environment, Res.string.demo_place_gate_detail),
        square = getString(environment, Res.string.demo_place_square),
        squareDetail = getString(environment, Res.string.demo_place_square_detail),
        cottage = getString(environment, Res.string.demo_place_cottage),
        cottageDetail = getString(environment, Res.string.demo_place_cottage_detail),
        shelter = getString(environment, Res.string.demo_place_shelter),
        shelterDetail = getString(environment, Res.string.demo_place_shelter_detail),
        closet = getString(environment, Res.string.demo_place_closet),
        closetDetail = getString(environment, Res.string.demo_place_closet_detail),
        species = getString(environment, Res.string.demo_pet_species),
        aunt = getString(environment, Res.string.demo_contact_ewa),
        uncle = getString(environment, Res.string.demo_contact_jan),
        water = getString(environment, Res.string.demo_supply_water),
        food = getString(environment, Res.string.demo_supply_food),
        torch = getString(environment, Res.string.demo_supply_torch),
    )
}
