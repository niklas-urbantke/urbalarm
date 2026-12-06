package de.urbalarm.screenshots

import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.model.Station

// Beispieldaten für Screenshots, angelehnt an die echte Wohnung.
internal object SampleData {
    val stations = listOf("Küche", "Wohnzimmer", "Bad", "Balkon").mapIndexed { index, name ->
        Station(id = "station-$index", name = name, secret = "%032x".format(index + 1), createdAtMillis = index.toLong(), neverFirst = name == "Balkon")
    }
    val masterCode = MasterCode("%032x".format(99))
}
