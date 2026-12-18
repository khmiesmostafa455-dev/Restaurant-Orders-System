import { Component, OnInit } from '@angular/core'; import { HttpErrorResponse } from '@angular/common/http'; import { RestaurantService,User,MenuItem,Order,OrderLine } from './restaurant.service';
@Component({selector:'app-root',templateUrl:'./app.component.html',styleUrls:['./app.component.css']})
export class AppComponent implements OnInit {
 tab='menu'; loggedIn=!!sessionStorage.getItem('restaurantAuth'); username='admin';password='admin123'; error='';success=''; loading=false;
 users:User[]=[];menu:MenuItem[]=[];orders:Order[]=[];page=0;totalPages=0;search='';
 userForm:User={firstName:'',lastName:'',email:''};editingUser:number|null=null;
 menuForm:MenuItem={name:'',description:'',price:0,available:true};editingMenu:number|null=null;
 orderUserId:number|null=null;orderLines:OrderLine[]=[{menuItemId:0,quantity:1}];
 constructor(private api:RestaurantService){}
 ngOnInit(){if(this.loggedIn)this.loadAll();}
 login(){this.error='';const encoded=btoa(this.username+':'+this.password);sessionStorage.setItem('restaurantAuth',encoded);this.loggedIn=true;this.loadAll();}
 logout(){sessionStorage.removeItem('restaurantAuth');this.loggedIn=false;this.users=[];this.menu=[];this.orders=[];}
 loadAll(){this.loadMenu();this.loadOrders();this.loadUsers();}
 fail(e:HttpErrorResponse){this.error=e.status===401?'اسم المستخدم أو كلمة المرور غير صحيحة':e.status===403?'الحساب الحالي ليس لديه صلاحية لتنفيذ العملية':e.error?.message||'حصل خطأ. تأكد أن Backend شغال.';this.success='';}
 done(msg:string){this.success=msg;this.error='';}
 loadUsers(){this.api.users().subscribe({next:x=>this.users=x,error:e=>{if(e.status!==403)this.fail(e)}})} loadMenu(){this.api.menu().subscribe({next:x=>this.menu=x,error:e=>this.fail(e)})}
 loadOrders(){this.api.orders(this.page).subscribe({next:x=>{this.orders=x.content||[];this.totalPages=x.totalPages||0},error:e=>this.fail(e)})}
 setTab(t:string){this.tab=t;this.error='';this.success='';}
 saveUser(){const req={...this.userForm};const call=this.editingUser?this.api.updateUser(this.editingUser,req):this.api.createUser(req);call.subscribe({next:()=>{this.done('تم حفظ بيانات العميل');this.resetUser();this.loadUsers()},error:e=>this.fail(e)});}
 editUser(u:User){this.userForm={...u};this.editingUser=u.id||null;} resetUser(){this.userForm={firstName:'',lastName:'',email:''};this.editingUser=null;} deleteUser(id:number){if(confirm('تأكيد حذف العميل؟'))this.api.deleteUser(id).subscribe({next:()=>{this.done('تم الحذف');this.loadUsers()},error:e=>this.fail(e)});}
 saveMenu(){const req={...this.menuForm};const call=this.editingMenu?this.api.updateMenu(this.editingMenu,req):this.api.createMenu(req);call.subscribe({next:()=>{this.done('تم حفظ الصنف');this.resetMenu();this.loadMenu()},error:e=>this.fail(e)});}
 editMenu(m:MenuItem){this.menuForm={...m};this.editingMenu=m.id||null;} resetMenu(){this.menuForm={name:'',description:'',price:0,available:true};this.editingMenu=null;} deleteMenu(id:number){if(confirm('تأكيد حذف الصنف؟'))this.api.deleteMenu(id).subscribe({next:()=>{this.done('تم حذف الصنف');this.loadMenu()},error:e=>this.fail(e)});}
 searchMenu(){if(!this.search.trim()){this.loadMenu();return;}this.api.searchMenu(this.search).subscribe({next:x=>this.menu=x,error:e=>this.fail(e)})}
 addLine(){this.orderLines.push({menuItemId:0,quantity:1})} removeLine(i:number){this.orderLines.splice(i,1);}
 createOrder(){if(!this.orderUserId){this.error='اختار العميل أولاً';return;}const items=this.orderLines.filter(x=>x.menuItemId&&x.quantity>0);if(!items.length){this.error='أضف صنفاً واحداً على الأقل';return;}this.api.createOrder({userId:this.orderUserId,items}).subscribe({next:()=>{this.done('تم إنشاء الطلب وحساب الإجمالي');this.orderLines=[{menuItemId:0,quantity:1}];this.loadOrders()},error:e=>this.fail(e)});}
 changeStatus(o:Order,event:any){this.api.status(o.id,event.target.value).subscribe({next:()=>{this.done('تم تحديث حالة الطلب');this.loadOrders()},error:e=>this.fail(e)})}
 deleteOrder(id:number){if(confirm('تأكيد حذف الطلب؟'))this.api.deleteOrder(id).subscribe({next:()=>{this.done('تم حذف الطلب');this.loadOrders()},error:e=>this.fail(e)});}
 nextPage(n:number){if(n>=0&&n<this.totalPages){this.page=n;this.loadOrders();}}
 isAdmin(){return this.username==='admin';}
}
