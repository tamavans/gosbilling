/*  This is the main function for capturing the signature from the pad */
function captureSignature()
{
	var signatureBase64;
	var signatureText;
	
	try
	{
		if(!wgssSignatureSDK.running || null == dynCapt)
		{
			print("Session error. Restarting the session.");
			actionWhenRestarted(window.Capture);   // See SigCaptX-SessionControl.js
			return;
		}

		// Construct a hash object to contain the hash
		var hash = new wgssSignatureSDK.Hash(onHashConstructor);
	}catch(e){
		print(e);
	}
	
	function onHashConstructor(hashV, status)
	{
		if(wgssSignatureSDK.ResponseStatus.OK == status)
		{
			GetHash(hash, onGetInitialHash);
		}
		else
		{
			print("Hash Constructor error: " + status);
			
			if(wgssSignatureSDK.ResponseStatus.INVALID_SESSION == status)
			{
				print("Error: invalid session. Restarting the session.");
				actionWhenRestarted(window.Capture);
			}
		}
	}
	
	// If the hash value has been calculated successfully next steps is to capture the signature
	function onGetInitialHash()
	{
		var fullName = document.getElementById("clienteNombre").value;
		var motivoFirma = document.getElementById("motivoFirma").value;
		
		dynCapt.Capture(sigCtl, fullName, motivoFirma, hash, null, onDynCaptCapture);
	}
	
	function onDynCaptCapture(dynCaptV, SigObjV, status)
	{
		if(wgssSignatureSDK.ResponseStatus.INVALID_SESSION == status)
		{
			print("Error: invalid session. Restarting the session.");
			actionWhenRestarted(window.Capture);  // See SigCaptX-SessionControl.js
		}
		else
		{
			/* Check the status returned from the signature capture */
			switch( status ) 
			{
				case wgssSignatureSDK.DynamicCaptureResult.DynCaptOK:
					print("Signature captured successfully");
					
					sigObj = SigObjV;
					
					var outputFlags = wgssSignatureSDK.RBFlags.RenderOutputBase64 | wgssSignatureSDK.RBFlags.RenderColor32BPP;
					
					sigObj.RenderBitmap(BITMAP_IMAGEFORMAT, 228, 134, BITMAP_INKWIDTH, BITMAP_INKCOLOR, BITMAP_BACKGROUNDCOLOR, outputFlags, BITMAP_PADDING_X, BITMAP_PADDING_Y, onRenderBitmap);
					break;
					
				case wgssSignatureSDK.DynamicCaptureResult.DynCaptCancel:
					PF('buttonFirmarWacom').enable();
					print("Signature capture cancelled");
					break;
					
				case wgssSignatureSDK.DynamicCaptureResult.DynCaptPadError:
					print("No capture service available");
					break;
					
				case wgssSignatureSDK.DynamicCaptureResult.DynCaptError:
					print("Tablet Error");
					break;
					
				case wgssSignatureSDK.DynamicCaptureResult.DynCaptNotLicensed:
					print("No valid Signature Capture licence found");
					break;
					
				default: 
					print("Capture Error " + status);
				break;
			}
		}
	}
	
	function onRenderBitmap(sigObjV, bmpObj, status) 
	{
		if(wgssSignatureSDK.ResponseStatus.OK == status) 
		{
			print("Signature base64_image:>"+bmpObj+"<")
			
			signatureBase64 = bmpObj;
			
			sigObjV.GetSigText(onGetSigText);
		} 
		else 
		{
			print("Signature Render Bitmap error: " + status);
		}
	}
  
	/* This function takes the SigText value returned by the callback and places it in the txtSignature tag on the form */
	function onGetSigText(sigObjV, text, status) 
	{
		if(wgssSignatureSDK.ResponseStatus.OK == status)
		{
			print("Signature text:>"+text+"<")
			
			signatureText = text;
        
			firmar([{name:'signatureBase64', value:signatureBase64}, {name:'signatureText', value:text}, {name:'contentType', value:'image/bmp'}]);
		}
		else 
		{
			print("Signature Render Bitmap error: " + status);
		}
	}
}

// This function calculates a hash value using the first and last names on the HTML form
function GetHash(hash, callback)
{
	print("Creating hash:");
	hash.Clear(onClear);
  
	function onClear(hashV, status)
	{
		if(wgssSignatureSDK.ResponseStatus.OK == status) 
		{
			hash.PutType(wgssSignatureSDK.HashType.HashMD5, onPutType);
		} 
		else 
		{
			print("Hash Clear error: " + status);
		}
	}
	
	function onPutType(hashV, status)
	{
		if(wgssSignatureSDK.ResponseStatus.OK == status) 
		{
			var vFname = new wgssSignatureSDK.Variant();
			vFname.Set(document.getElementById("clienteNombre").value);
			hash.Add(vFname, onAddFname);
		} 
		else 
		{
			print("Hash PutType error: " + status);
		}
	}
	
	function onAddFname(hashV, status)
	{
		if(wgssSignatureSDK.ResponseStatus.OK == status) 
		{
			var vLname = new wgssSignatureSDK.Variant();
			vLname.Set("");
			hash.Add(vLname, onAddLname);
		} 
		else 
		{
			print("Hash Add error: " + status);
		}
	}
	
	function onAddLname(hashV, status)
	{
		if(wgssSignatureSDK.ResponseStatus.OK == status) 
		{
			callback();
		} 
		else 
		{
			print("Hash Add error: " + status);
		}
	}
}