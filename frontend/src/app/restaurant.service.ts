import { Injectable } from '@angular/core'; import { HttpClient, HttpParams } from '@angular/common/http'; import { Observable } from 'rxjs';
export interface User {id?:number;firstName:string;lastName:string;email:string}
export interface MenuItem {id?:number;name:string;description:string;price:number;available:boolean}
export interface OrderLine {menuItemId:number;quantity:number}
export interface Order {id:number;userId:number;userName:string;status:string;totalPrice:number;items:{id:number;menuItemId:number;menuItemName:string;quantity:number;unitPrice:number;subtotal:number}[]}
@Injectable({providedIn:'root'}) export class RestaurantService {private base='http://localhost:8080';constructor(private http:HttpClient){}
 users():Observable<User[]>{return this.http.get<User[]>(this.base+'/users')} createUser(x:User){return this.http.post<User>(this.base+'/users',x)} updateUser(id:number,x:User){return this.http.put<User>(this.base+'/users/'+id,x)} deleteUser(id:number){return this.http.delete(this.base+'/users/'+id)}
 menu():Observable<MenuItem[]>{return this.http.get<MenuItem[]>(this.base+'/menu')} searchMenu(q:string){return this.http.get<MenuItem[]>(this.base+'/menu/search',{params:{name:q}})} createMenu(x:MenuItem){return this.http.post<MenuItem>(this.base+'/menu',x)} updateMenu(id:number,x:MenuItem){return this.http.put<MenuItem>(this.base+'/menu/'+id,x)} deleteMenu(id:number){return this.http.delete(this.base+'/menu/'+id)}
 orders(page=0){return this.http.get<any>(this.base+'/orders',{params:new HttpParams().set('page',page).set('size',10)})} createOrder(x:any){return this.http.post<Order>(this.base+'/orders',x)} updateOrder(id:number,x:any){return this.http.put<Order>(this.base+'/orders/'+id,x)} status(id:number,status:string){return this.http.patch<Order>(this.base+'/orders/'+id+'/status',{status})} deleteOrder(id:number){return this.http.delete(this.base+'/orders/'+id)}
}
