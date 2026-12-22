import 'package:flutter/material.dart';
import '../models.dart';
/// Chat Cuido: chat interno estilo WhatsApp. Sin WhatsApp externo.
class ChatScreen extends StatefulWidget{const ChatScreen({super.key,required this.caregiver});final Caregiver caregiver;
@override State<ChatScreen> createState()=>_ChatScreenState();}
class _ChatScreenState extends State<ChatScreen>{final _ctrl=TextEditingController();
final _msgs=<ChatMessage>[const ChatMessage(text:'Hola, escríbeme por Chat Cuido y coordinamos aquí.',mine:false)];
void _send([String? quick]){final t=(quick??_ctrl.text).trim();if(t.isEmpty)return;
setState((){_msgs.add(ChatMessage(text:t,mine:true));_ctrl.clear();});
Future.delayed(const Duration(milliseconds:800),(){if(mounted)setState(()=>_msgs.add(const ChatMessage(text:'Perfecto, lo coordinamos por aquí en Cuido.',mine:false)));});}
@override Widget build(BuildContext context)=>Scaffold(appBar:AppBar(title:Text('Chat Cuido · ${widget.caregiver.name}')),
body:Column(children:[Expanded(child:Container(color:const Color(0xFFECE5DD),child:ListView.builder(padding:const EdgeInsets.all(16),itemCount:_msgs.length,
itemBuilder:(_,i){final m=_msgs[i];return Align(alignment:m.mine?Alignment.centerRight:Alignment.centerLeft,
child:Container(margin:const EdgeInsets.only(bottom:8),padding:const EdgeInsets.all(12),
decoration:BoxDecoration(color:m.mine?const Color(0xFFD9FDD3):Colors.white,borderRadius:BorderRadius.circular(16)),
child:Text(m.mine?'${m.text}  ✓✓':m.text)));}))),
SingleChildScrollView(scrollDirection:Axis.horizontal,child:Row(children:['Hola, ¿tienes disponibilidad?','Mi mascota es tranquila','¿Me mandas fotos?']
.map((t)=>Padding(padding:const EdgeInsets.all(6),child:ActionChip(label:Text(t),onPressed:()=>_send(t)))).toList())),
Padding(padding:const EdgeInsets.all(12),child:Row(children:[Expanded(child:TextField(controller:_ctrl,decoration:const InputDecoration(hintText:'Escribe en Chat Cuido',border:OutlineInputBorder()))),
IconButton(icon:const Icon(Icons.send),onPressed:()=>_send())]))]));}
