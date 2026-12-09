import 'dart:async';
import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';
import '../models/app_session.dart';
import '../models/route_dto.dart';
import '../models/route_item_display.dart';
import '../providers/external_api_client.dart';

class LiveViewScreen extends StatefulWidget {
  const LiveViewScreen({super.key, required this.session, required this.route, required this.routeItems, required this.accessToken});
  final AppSession session; final RouteDto route; final Future<String> Function() accessToken;
  final List<RouteItemDisplay> routeItems;
  @override State<LiveViewScreen> createState() => _LiveViewScreenState();
}
class _LiveViewScreenState extends State<LiveViewScreen> {
  final _map = MapController(); Timer? _timer; List<_LiveCar> _cars = const []; String? _error; int? _selected; var _fittedRoute = false;
  @override void initState() { super.initState(); _load(); _timer = Timer.periodic(const Duration(seconds: 10), (_) => _load()); }
  @override void dispose() { _timer?.cancel(); super.dispose(); }
  Future<void> _load() async {
    final id=widget.route.serverId; if (id==null) return;
    try { final api=ExternalApiClient.forSession(accessToken: widget.accessToken, session: widget.session);
      final response=await api.get('/api/external/route/$id/live-view');
      final cars=(jsonDecode(response.body) as List).map((v)=>_LiveCar.fromJson(v)).where((v)=>v.latitude!=null&&v.longitude!=null).toList();
      if(mounted) { setState(() { _cars=cars; _error=null; }); _fitRoute(); }
    } catch (_) { if(mounted) setState(()=>_error='Unable to load Live view.'); }
  }
  void _select(_LiveCar car) { setState(()=>_selected=car.carNumber); _map.move(LatLng(car.latitude!,car.longitude!),16); }
  void _fitRoute() {
    if (_fittedRoute) return;
    final points = widget.routeItems.where((item) => item.item.latitude != null && item.item.longitude != null)
        .map((item) => LatLng(item.item.latitude!, item.item.longitude!)).toList();
    if (points.isEmpty) return;
    _fittedRoute = true;
    WidgetsBinding.instance.addPostFrameCallback((_) => _map.fitCamera(CameraFit.bounds(bounds: LatLngBounds.fromPoints(points), padding: const EdgeInsets.all(48))));
  }
  @override Widget build(BuildContext context) { final matches=_cars.where((c)=>c.carNumber==_selected); final selected=matches.isEmpty ? null : matches.first;
    return Scaffold(appBar: AppBar(title: const Text('Live view'), actions:[IconButton(onPressed:_load,icon:const Icon(Icons.refresh))]),
      body: Column(children:[Expanded(child: FlutterMap(mapController:_map,options:const MapOptions(initialCenter:LatLng(39.0,-77.0),initialZoom:8),children:[
        TileLayer(urlTemplate:'https://tile.openstreetmap.org/{z}/{x}/{y}.png',userAgentPackageName:'com.rallyapp.rallymaster'),
        MarkerLayer(markers:_cars.map((c)=>Marker(point:LatLng(c.latitude!,c.longitude!),width:82,height:72,child:GestureDetector(onTap:()=>_select(c),child:Column(children:[const Icon(Icons.directions_car,color:Colors.blue,size:34),Container(color:Colors.white,padding:const EdgeInsets.symmetric(horizontal:4),child:Text('Car ${c.carNumber}',style:const TextStyle(fontWeight:FontWeight.bold,fontSize:11)))])))).toList())])),
        if(_error!=null) Padding(padding:const EdgeInsets.all(8),child:Text(_error!)),
        Container(height: selected==null?130:210,padding:const EdgeInsets.all(12),child:selected==null?ListView(children:_cars.map((c)=>ListTile(onTap:()=>_select(c),leading:const Icon(Icons.directions_car),title:Text('Car ${c.carNumber} · ${c.driverLastName ?? ''} / ${c.navigatorLastName ?? ''}'),subtitle:Text('${_fresh(c.recordedAt)} · ${c.speed?.toStringAsFixed(1) ?? '—'} speed · ±${c.accuracy?.toStringAsFixed(0) ?? '—'} m'))).toList()):Column(crossAxisAlignment:CrossAxisAlignment.start,children:[Text('Car ${selected.carNumber} · ${selected.driverLastName ?? ''} / ${selected.navigatorLastName ?? ''}',style:Theme.of(context).textTheme.titleMedium),Text('${_fresh(selected.recordedAt)} · Heading ${selected.heading?.toStringAsFixed(0) ?? '—'}° · ${selected.speed?.toStringAsFixed(1) ?? '—'} speed · ±${selected.accuracy?.toStringAsFixed(0) ?? '—'} m'),const SizedBox(height:8),Text('Provisional score: ${selected.provisionalScore}   Official score: ${selected.officialScore}'),Text('Latest status: ${selected.latestStatus ?? 'No checkpoint result'}'),Text('Completed: ${selected.completedCheckpoints.isEmpty ? 'None' : selected.completedCheckpoints.join(', ')}'),TextButton(onPressed:()=>setState(()=>_selected=null),child:const Text('Show all competitors'))]))])); }
  String _fresh(DateTime? time) => time==null?'No update': '${DateTime.now().difference(time).inSeconds}s ago';
}
class _LiveCar { const _LiveCar({this.carNumber,this.driverLastName,this.navigatorLastName,this.recordedAt,this.latitude,this.longitude,this.heading,this.speed,this.accuracy,this.provisionalScore=0,this.officialScore=0,this.latestStatus,this.completedCheckpoints=const []});
 final int? carNumber; final String? driverLastName,navigatorLastName,latestStatus; final DateTime? recordedAt; final double? latitude,longitude,heading,speed,accuracy; final int provisionalScore,officialScore; final List<String> completedCheckpoints;
 factory _LiveCar.fromJson(dynamic json) { final m=json as Map<String,dynamic>; return _LiveCar(carNumber:(m['carNumber'] as num?)?.toInt(),driverLastName:m['driverLastName'],navigatorLastName:m['navigatorLastName'],recordedAt:m['recordedAtEpochMillis']==null?null:DateTime.fromMillisecondsSinceEpoch((m['recordedAtEpochMillis'] as num).toInt()),latitude:(m['latitude'] as num?)?.toDouble(),longitude:(m['longitude'] as num?)?.toDouble(),heading:(m['heading'] as num?)?.toDouble(),speed:(m['speed'] as num?)?.toDouble(),accuracy:(m['accuracy'] as num?)?.toDouble(),provisionalScore:(m['provisionalScore'] as num?)?.toInt()??0,officialScore:(m['officialScore'] as num?)?.toInt()??0,latestStatus:m['latestStatus'],completedCheckpoints:(m['completedCheckpoints'] as List? ?? const []).cast<String>()); }
}
