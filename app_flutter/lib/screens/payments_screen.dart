import 'package:flutter/material.dart';
import '../models.dart';
/// Pago dentro de Cuido: QR Nequi/Nu/Bancolombia del cuidador, comprobante bonito y detallado.
class PaymentsScreen extends StatefulWidget{const PaymentsScreen({super.key,required this.caregiver,required this.service});
final Caregiver caregiver;final String service;@override State<PaymentsScreen> createState()=>_PaymentsScreenState();}
class _PaymentsScreenState extends State<PaymentsScreen>{String _method='Nequi';
@override Widget build(BuildContext context){final amount=widget.caregiver.prices[widget.service]??widget.caregiver.priceCop;
final pay=Payment(folio:'CUIDO-000001',method:_method,amountCop:amount,status:'Pendiente de verificación');
return Scaffold(appBar:AppBar(title:const Text('Pagar en Cuido')),body:ListView(padding:const EdgeInsets.all(20),children:[
Text('${widget.service} con ${widget.caregiver.name}',style:const TextStyle(fontSize:20,fontWeight:FontWeight.w800)),
...['Nequi','Nu','Bancolombia'].map((m)=>RadioListTile<String>(value:m,groupValue:_method,onChanged:(v)=>setState(()=>_method=v!),
title:Text(m),subtitle:Text(m=='Nequi'?widget.caregiver.qrNequi:m=='Nu'?widget.caregiver.qrNu:widget.caregiver.qrBancolombia),
secondary:const Icon(Icons.qr_code_2,size:44))),
const ListTile(leading:Icon(Icons.upload_file),title:Text('Subir comprobante de pago')),
Card(child:Padding(padding:const EdgeInsets.all(20),child:Column(children:[
const Text('🐾 Cuido',style:TextStyle(fontSize:26,fontWeight:FontWeight.w900,color:Color(0xFFFF6B4A))),
const Text('Comprobante de pago',style:TextStyle(fontSize:20,fontWeight:FontWeight.w800)),
Text('Folio ${pay.folio} · ${pay.status}'),const Divider(),
_row('Cuidador',widget.caregiver.name),_row('Servicio',widget.service),_row('Método',pay.method),
_row('Servicio','\$${pay.amountCop} COP'),_row('Tarifa cliente 5%','\$${pay.feeCop} COP'),
_row('Total','\$${pay.totalCop} COP'),
const Text('Pago protegido: se libera al cuidador al completar el servicio, menos 12% de comisión.')]))),
FilledButton(onPressed:()=>ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content:Text('Pago registrado en Cuido'))),
child:const Text('Registrar pago'))]));}
Widget _row(String k,String v)=>Padding(padding:const EdgeInsets.symmetric(vertical:5),
child:Row(mainAxisAlignment:MainAxisAlignment.spaceBetween,children:[Text(k),Text(v,style:const TextStyle(fontWeight:FontWeight.w700))]));}
