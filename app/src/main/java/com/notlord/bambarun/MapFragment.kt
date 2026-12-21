package com.notlord.bambarun

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.notlord.bambarun.model.Score
import com.notlord.bambarun.model.ScoreRepository

class MapFragment : Fragment(), OnMapReadyCallback {

    private var googleMap: GoogleMap? = null
    private var pendingTarget: LatLng? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_map, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment = childFragmentManager
            .findFragmentById(R.id.map_FRAGMENT) as SupportMapFragment
        mapFragment.getMapAsync(this)              // המפה תגיע מאוחר יותר
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.uiSettings.isZoomControlsEnabled = true
        showScores(ScoreRepository(requireContext()).getAll())
        pendingTarget?.let { zoomTo(it.latitude, it.longitude) }
        pendingTarget = null
    }

    private fun showScores(scores: List<Score>) {
        val map = googleMap ?: return
        for (s in scores) {
            val lat = s.lat ?: continue           // שיא בלי מיקום: בלי Marker
            val lng = s.lng ?: continue
            map.addMarker(
                MarkerOptions()
                    .position(LatLng(lat, lng))
                    .title("${s.name} · ${s.score}")
            )
        }
    }

    fun zoomTo(lat: Double, lng: Double) {
        val map = googleMap
        if (map == null) {                         // המפה עוד לא מוכנה
            pendingTarget = LatLng(lat, lng)
            return
        }
        map.animateCamera(
            CameraUpdateFactory.newLatLngZoom(LatLng(lat, lng), 15f)
        )
    }
}