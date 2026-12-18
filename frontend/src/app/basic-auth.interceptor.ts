import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler } from '@angular/common/http';
@Injectable()
export class BasicAuthInterceptor implements HttpInterceptor {
 intercept(req:HttpRequest<any>,next:HttpHandler){const raw=sessionStorage.getItem('restaurantAuth');if(!raw)return next.handle(req);return next.handle(req.clone({setHeaders:{Authorization:'Basic '+raw}}));}
}
