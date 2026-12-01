package pl.gotowi.ui.onboarding

import org.jetbrains.compose.resources.getString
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

suspend fun localizedDemoText(language: String?): DemoText {
    // A switch can re-seed the demo before Compose has recomposed with the new locale.
    language?.let(::applyResourceLanguage)
    return DemoText(
        household = getString(Res.string.demo_household),
        gate = getString(Res.string.demo_place_gate),
        gateDetail = getString(Res.string.demo_place_gate_detail),
        square = getString(Res.string.demo_place_square),
        squareDetail = getString(Res.string.demo_place_square_detail),
        cottage = getString(Res.string.demo_place_cottage),
        cottageDetail = getString(Res.string.demo_place_cottage_detail),
        shelter = getString(Res.string.demo_place_shelter),
        shelterDetail = getString(Res.string.demo_place_shelter_detail),
        closet = getString(Res.string.demo_place_closet),
        closetDetail = getString(Res.string.demo_place_closet_detail),
        species = getString(Res.string.demo_pet_species),
        aunt = getString(Res.string.demo_contact_ewa),
        uncle = getString(Res.string.demo_contact_jan),
        water = getString(Res.string.demo_supply_water),
        food = getString(Res.string.demo_supply_food),
        torch = getString(Res.string.demo_supply_torch),
    )
}
